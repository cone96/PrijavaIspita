package nemanjav.soa_b.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import nemanjav.soa_b.dto.IspitDTO;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.entity.IspitniRok;
import nemanjav.soa_b.entity.Sala;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

/**
 * Lista ispita: Specification + Pageable i provera da je N+1 rešen
 * (broj SQL naredbi ne zavisi od broja ispita na stranici).
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class IspitRepositoryTest {

    private static final int BROJ_ISPITA = 5;

    @Autowired
    private TestEntityManager em;

    @Autowired
    private IspitRepository ispitRepository;

    private IspitniRok rok;

    @BeforeEach
    void podaci() {
        LocalDate danas = LocalDate.now();
        rok = em.persist(new IspitniRok("Rok 368/2026", danas.plusDays(20), danas.plusDays(30),
                danas.minusDays(1), danas.plusDays(10)));
        IspitniRok drugi = em.persist(new IspitniRok("Drugi 368/26", danas.plusDays(40),
                danas.plusDays(50), danas.minusDays(1), danas.plusDays(30)));

        long seme = System.nanoTime() % 1_000_000;
        Sala s1 = em.persist(new Sala("N1" + String.format("%06d", seme), 28));
        Sala s2 = em.persist(new Sala("N2" + String.format("%06d", seme), 28));

        for (int i = 0; i < BROJ_ISPITA; i++) {
            Ispit ispit = new Ispit("Ispit " + i + " 368/2026", LocalDateTime.now().plusDays(25),
                    rok, "Nastavnik 368/2026");
            ispit.setSale(Set.of(s1, s2));
            em.persist(ispit);
        }
        // Jedan ispit u drugom roku, ne sme da uđe u filter.
        Ispit ostali = new Ispit("Van roka 368/2026", LocalDateTime.now().plusDays(45),
                drugi, "Nastavnik 368/2026");
        ostali.setSale(Set.of(s1));
        em.persist(ostali);

        em.flush();
        em.clear();   // da se sve čita iz baze, a ne iz persistence context-a
    }

    @Test
    void filterPoRokuISortiranje() {
        Page<Ispit> stranica = ispitRepository.findAll(
                IspitSpecifications.uRoku(rok.getId()), PageRequest.of(0, 2, Sort.by("id")));

        assertThat(stranica.getTotalElements()).isEqualTo(BROJ_ISPITA);
        assertThat(stranica.getTotalPages()).isEqualTo(3);
        assertThat(stranica.getContent()).hasSize(2);
        assertThat(stranica.getContent())
                .allMatch(i -> i.getIspitniRok().getId().equals(rok.getId()));
    }

    @Test
    void nepoznatRokDajePraznuStranicu() {
        Page<Ispit> stranica = ispitRepository.findAll(
                IspitSpecifications.uRoku(999_999), PageRequest.of(0, 10));

        assertThat(stranica.getTotalElements()).isZero();
    }

    @Test
    void listaSaSalamaBezNPlusJedan() {
        Statistics stat = em.getEntityManager().getEntityManagerFactory()
                .unwrap(SessionFactory.class).getStatistics();
        stat.clear();

        // Isti postupak kao IspitService.getPage.
        Page<Ispit> stranica = ispitRepository.findAll(
                IspitSpecifications.uRoku(rok.getId()), PageRequest.of(0, 10, Sort.by("id")));
        ispitRepository.fetchSale(stranica.map(Ispit::getId).getContent());
        List<IspitDTO> dto = stranica.getContent().stream().map(IspitDTO::from).toList();

        assertThat(dto).hasSize(BROJ_ISPITA);
        assertThat(dto).allMatch(i -> i.saleIds().size() == 2);

        // 1) stranica ispita, 2) sale za sve ispite. COUNT(*) se preskače jer je
        // prva stranica nepotpuna. Bez fetchSale bi bilo 1 + BROJ_ISPITA naredbi.
        assertThat(stat.getPrepareStatementCount()).isEqualTo(2);
    }
}
