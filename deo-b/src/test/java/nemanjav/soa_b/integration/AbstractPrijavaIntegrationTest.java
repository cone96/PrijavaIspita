package nemanjav.soa_b.integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.entity.IspitniRok;
import nemanjav.soa_b.entity.Sala;
import nemanjav.soa_b.entity.Student;
import nemanjav.soa_b.repository.IspitRepository;
import nemanjav.soa_b.repository.IspitniRokRepository;
import nemanjav.soa_b.repository.SalaRepository;
import nemanjav.soa_b.repository.StudentRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Integracioni test ključne operacije (prijava ispita) kroz ceo stek:
 * HTTP -> kontroler -> servis -> JPA -> MySQL, sa commit-om.
 *
 * Podklase biraju verziju servisa (prijava.mode), pa se isti test izvršava
 * i za pesimističku i za optimističku verziju. Podaci nose broj indeksa
 * i brišu se posle svakog testa.
 */
abstract class AbstractPrijavaIntegrationTest {

    static final BigDecimal POCETNO_STANJE = new BigDecimal("5000.00");
    static final BigDecimal NAKNADA = new BigDecimal("1300.00");
    static final int KAPACITET = 28;          // 20 + c, c = 8
    static final int ZAHTEVA = 50;            // kao LoadTestClient

    @Autowired
    TestRestTemplate http;      // baza URL-a uključuje port i context-path /api

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    StudentRepository studentRepository;

    @Autowired
    IspitRepository ispitRepository;

    @Autowired
    IspitniRokRepository ispitniRokRepository;

    @Autowired
    SalaRepository salaRepository;

    IspitniRok rok;
    Sala sala;
    Ispit ispit;
    final List<Student> studenti = new ArrayList<>();

    @BeforeEach
    void podaci() {
        long seme = System.nanoTime() % 1_000_000;
        LocalDate danas = LocalDate.now();

        rok = ispitniRokRepository.save(new IspitniRok("IT 368/2026",
                danas.plusDays(20), danas.plusDays(40), danas.minusDays(1), danas.plusDays(10)));
        sala = salaRepository.save(new Sala("IT" + String.format("%06d", seme), KAPACITET));

        Ispit novi = new Ispit("IT ispit 368/2026", LocalDateTime.now().plusDays(30).withNano(0),
                rok, "Nastavnik 368/2026");
        novi.setSale(Set.of(sala));
        ispit = ispitRepository.save(novi);

        for (int i = 0; i < ZAHTEVA; i++) {
            studenti.add(studentRepository.save(new Student("IT 368/2026", "Student " + i,
                    String.format("368%05d%02d", seme % 100_000, i), POCETNO_STANJE)));
        }
    }

    @AfterEach
    void ocisti() {
        // Redosled zbog stranih ključeva.
        jdbc.update("DELETE FROM prijava WHERE ispit_id = ?", ispit.getId());
        jdbc.update("DELETE FROM ispit_sala WHERE ispit_id = ?", ispit.getId());
        jdbc.update("DELETE FROM ispit WHERE id = ?", ispit.getId());
        jdbc.update("DELETE FROM sala WHERE id = ?", sala.getId());
        studenti.forEach(s -> jdbc.update("DELETE FROM student WHERE id = ?", s.getId()));
        jdbc.update("DELETE FROM ispitni_rok WHERE id = ?", rok.getId());
        studenti.clear();
    }

    @Test
    void prijavaPaOdjavaVracaNovac() {
        Student s = studenti.get(0);

        ResponseEntity<Map> prijava = prijavi(s.getId());
        assertThat(prijava.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(prijava.getBody().get("statusPrijave")).isEqualTo("PRIJAVLJEN");
        assertThat(prijava.getBody().get("salaId")).isEqualTo(sala.getId());
        assertThat(stanje(s)).isEqualByComparingTo("3700.00");
        assertThat(brojPrijavljenih()).isEqualTo(1);

        // Duplikat aktivne prijave.
        assertThat(prijavi(s.getId()).getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        Integer prijavaId = (Integer) prijava.getBody().get("id");
        ResponseEntity<Map> odjava = http.exchange("/prijave/" + prijavaId,
                HttpMethod.DELETE, null, Map.class);
        assertThat(odjava.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(odjava.getBody().get("statusPrijave")).isEqualTo("ODJAVLJEN");
        assertThat(stanje(s)).isEqualByComparingTo("5000.00");
        assertThat(brojPrijavljenih()).isZero();

        // Ponovna prijava posle odjave je dozvoljena.
        assertThat(prijavi(s.getId()).getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    // 50 različitih studenata istovremeno prijavljuje isti ispit sa 28 mesta.
    @Test
    void istovremenePrijaveNePrelazeKapacitet() throws Exception {
        ExecutorService pul = Executors.newFixedThreadPool(ZAHTEVA);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<HttpStatus>> rezultati = new ArrayList<>();

        try {
            for (Student s : studenti) {
                rezultati.add(pul.submit(() -> {
                    start.await();          // svi kreću u istom trenutku
                    return HttpStatus.valueOf(prijavi(s.getId()).getStatusCode().value());
                }));
            }
            start.countDown();

            int uspesnih = 0;
            int odbijenih = 0;
            for (Future<HttpStatus> f : rezultati) {
                HttpStatus st = f.get(60, TimeUnit.SECONDS);
                if (st == HttpStatus.CREATED) {
                    uspesnih++;
                } else if (st == HttpStatus.CONFLICT) {
                    odbijenih++;
                }
            }

            // Samo 201 i 409, nikad 500.
            assertThat(uspesnih + odbijenih).isEqualTo(ZAHTEVA);
            proveriUspesne(uspesnih);

            // Stanje u bazi mora da se slaže sa brojem uspešnih prijava.
            assertThat(aktivnihUBazi()).isEqualTo(uspesnih);
            assertThat(brojPrijavljenih()).isEqualTo(uspesnih);
            assertThat(zbirStanja()).isEqualByComparingTo(
                    POCETNO_STANJE.multiply(BigDecimal.valueOf(ZAHTEVA))
                            .subtract(NAKNADA.multiply(BigDecimal.valueOf(uspesnih))));
        } finally {
            pul.shutdownNow();
        }
    }

    // Pesimistička: tačno 28. Optimistička: ne sme preko 28 (vidi podklase).
    abstract void proveriUspesne(int uspesnih);

    // ---- pomoćne metode ----

    ResponseEntity<Map> prijavi(int studentId) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        String telo = "{\"studentId\":" + studentId + ",\"ispitId\":" + ispit.getId() + "}";
        return http.postForEntity("/prijave", new HttpEntity<>(telo, h), Map.class);
    }

    BigDecimal stanje(Student s) {
        return jdbc.queryForObject("SELECT stanje_racuna FROM student WHERE id = ?",
                BigDecimal.class, s.getId());
    }

    int brojPrijavljenih() {
        return jdbc.queryForObject("SELECT broj_prijavljenih FROM ispit WHERE id = ?",
                Integer.class, ispit.getId());
    }

    int aktivnihUBazi() {
        return jdbc.queryForObject("SELECT COUNT(*) FROM prijava WHERE ispit_id = ? "
                + "AND status_prijave = 'PRIJAVLJEN'", Integer.class, ispit.getId());
    }

    BigDecimal zbirStanja() {
        String ids = String.join(",", studenti.stream().map(s -> s.getId().toString()).toList());
        return jdbc.queryForObject("SELECT SUM(stanje_racuna) FROM student WHERE id IN (" + ids + ")",
                BigDecimal.class);
    }
}
