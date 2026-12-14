package nemanjav.soa_b.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Ceo integracioni test nad verzijom sa @Lock(PESSIMISTIC_WRITE).
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "prijava.mode=pessimistic")
@ActiveProfiles("test")
class PessimisticPrijavaIntegrationTest extends AbstractPrijavaIntegrationTest {

    // Zahtevi čekaju jedan na drugi (FOR UPDATE), pa se sala popuni tačno do kraja.
    @Override
    void proveriUspesne(int uspesnih) {
        assertThat(uspesnih).isEqualTo(KAPACITET);
    }
}
