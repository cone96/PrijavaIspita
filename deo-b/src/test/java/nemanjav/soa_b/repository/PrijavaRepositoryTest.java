package nemanjav.soa_b.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import nemanjav.soa_b.dto.PrijavljeniStudentDTO;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.entity.IspitniRok;
import nemanjav.soa_b.entity.Prijava;
import nemanjav.soa_b.entity.Sala;
import nemanjav.soa_b.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

/**
 * JPQL upiti koje koriste poslovna pravila prijave. @DataJpaTest diže samo
 * JPA sloj (entiteti + repozitorijumi) i svaki test vraća (rollback) na kraju.
 * Baza nije ugrađena (H2), već MySQL iz profila "test", jer je šema MySQL
 * i proverava se sa ddl-auto=validate.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PrijavaRepositoryTest {

    private static final BigDecimal NAKNADA = new BigDecimal("1300.00");

    @Autowired
    private TestEntityManager em;

    @Autowired
    private PrijavaRepository prijavaRepository;

    @Autowired
    private SalaRepository salaRepository;

    @Autowired
    private StudentRepository studentRepository;

    private IspitniRok rok;
    private IspitniRok drugiRok;
    private Sala mala;
    private Sala velika;
    private Ispit ispit;
    private Student ana;
    private Student bojan;

    @BeforeEach
    void podaci() {
        LocalDate danas = LocalDate.now();
        rok = em.persist(new IspitniRok("Rok 368/2026", danas.plusDays(20), danas.plusDays(30),
                danas.minusDays(1), danas.plusDays(10)));
        drugiRok = em.persist(new IspitniRok("Rok2 368/26", danas.plusDays(40), danas.plusDays(50),
                danas.minusDays(1), danas.plusDays(30)));

        // Sala sa 1 mestom da se lako popuni; druga sala ima 28 mesta.
        mala = em.persist(new Sala(oznaka("M"), 1));
        velika = em.persist(new Sala(oznaka("V"), 28));

        ispit = noviIspit(rok, "Baze 368/2026", mala, velika);

        ana = em.persist(new Student("Ana 368/2026", "Zivkovic", brInd(1), new BigDecimal("5000.00")));
        bojan = em.persist(new Student("Bojan 368/2026", "Antic", brInd(2), new BigDecimal("5000.00")));
        em.flush();
    }

    @Test
    void postojiAktivnaVidiSamoPrijavljene() {
        Prijava p = prijavi(ana, ispit, mala);

        assertThat(prijavaRepository.postojiAktivna(ana.getId(), ispit.getId())).isTrue();
        assertThat(prijavaRepository.postojiAktivna(bojan.getId(), ispit.getId())).isFalse();

        // Posle odjave je ponovna prijava dozvoljena.
        p.odjavi(LocalDateTime.now());
        em.flush();
        assertThat(prijavaRepository.postojiAktivna(ana.getId(), ispit.getId())).isFalse();
    }

    @Test
    void brojAktivnihURokuBrojiSamoTajRokIAktivne() {
        Ispit drugiIspit = noviIspit(rok, "Mreze 368/2026", velika);
        Ispit ispitUDrugomRoku = noviIspit(drugiRok, "OS 368/2026", velika);

        prijavi(ana, ispit, mala);
        prijavi(ana, drugiIspit, velika);
        prijavi(ana, ispitUDrugomRoku, velika);
        prijavi(ana, noviIspit(rok, "SPA 368/2026", velika), velika).odjavi(LocalDateTime.now());
        em.flush();

        // Dve aktivne u roku; odjavljena i ona iz drugog roka se ne broje.
        assertThat(prijavaRepository.brojAktivnihURoku(ana.getId(), rok.getId())).isEqualTo(2);
        assertThat(prijavaRepository.brojAktivnihURoku(ana.getId(), drugiRok.getId())).isEqualTo(1);
    }

    @Test
    void ukupanKapacitetJeZbirSala() {
        assertThat(salaRepository.ukupanKapacitet(ispit.getId())).isEqualTo(29);
    }

    @Test
    void slobodneSalePoIdjuBezPopunjenih() {
        assertThat(salaRepository.slobodneSale(ispit.getId()))
                .extracting(Sala::getId)
                .containsExactly(mala.getId(), velika.getId());

        // Mala sala ima jedno mesto; posle jedne prijave prva slobodna je velika.
        prijavi(ana, ispit, mala);

        assertThat(salaRepository.slobodneSale(ispit.getId()))
                .extracting(Sala::getId)
                .containsExactly(velika.getId());
    }

    @Test
    void aktivniNaIspituSortiraniPoPrezimenu() {
        prijavi(ana, ispit, mala);       // Zivkovic
        prijavi(bojan, ispit, velika);   // Antic

        List<PrijavljeniStudentDTO> lista = prijavaRepository.aktivniNaIspitu(ispit.getId());

        assertThat(lista).extracting(PrijavljeniStudentDTO::prezime)
                .containsExactly("Antic", "Zivkovic");
        assertThat(lista.get(0).salaOznaka()).isEqualTo(velika.getOznaka());
        assertThat(lista.get(1).brInd()).isEqualTo(ana.getBrInd());
    }

    @Test
    void izvedeniUpitZaBrojIndeksa() {
        assertThat(studentRepository.existsByBrInd(ana.getBrInd())).isTrue();
        assertThat(studentRepository.existsByBrInd("nema-ga")).isFalse();
        // Pri izmeni studenta njegov sopstveni broj indeksa nije duplikat.
        assertThat(studentRepository.existsByBrIndAndIdNot(ana.getBrInd(), ana.getId())).isFalse();
        assertThat(studentRepository.existsByBrIndAndIdNot(ana.getBrInd(), bojan.getId())).isTrue();
    }

    // ---- pomoćne metode ----

    private Ispit noviIspit(IspitniRok r, String naziv, Sala... sale) {
        Ispit i = new Ispit(naziv, LocalDateTime.now().plusDays(25), r, "Nastavnik 368/2026");
        i.setSale(Set.of(sale));
        return em.persist(i);
    }

    private Prijava prijavi(Student s, Ispit i, Sala sala) {
        Prijava p = em.persist(new Prijava(s, i, sala, NAKNADA, LocalDateTime.now()));
        em.flush();
        return p;
    }

    // Jedinstvene vrednosti (kolone su UNIQUE, a baza se deli sa ostalim testovima).
    private static final long SEME = System.nanoTime() % 1_000_000;

    private static String oznaka(String prefiks) {
        return prefiks + String.format("%06d", SEME);          // do 10 znakova
    }

    private static String brInd(int i) {
        return String.format("368%06d%d", SEME, i);            // 10 znakova
    }
}
