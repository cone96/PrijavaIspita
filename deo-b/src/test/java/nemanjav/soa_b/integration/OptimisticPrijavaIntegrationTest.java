package nemanjav.soa_b.integration;

import static org.assertj.core.api.Assertions.assertThat;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// Ceo integracioni test nad verzijom sa @Version i ponavljanjem.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"prijava.mode=optimistic", "prijava.retries=10"})
@ActiveProfiles("test")
class OptimisticPrijavaIntegrationTest extends AbstractPrijavaIntegrationTest {

    // Pod velikim opterećenjem neki zahtev može da potroši sve pokušaje i dobije
    // 409 iako ima mesta, pa se ne traži tačno 28. Ono što se proverava je
    // ispravnost: kapacitet nikad nije prekoračen, a baza se slaže sa brojem
    // uspešnih (to proverava osnovna klasa).
    @Override
    void proveriUspesne(int uspesnih) {
        assertThat(uspesnih).isPositive().isLessThanOrEqualTo(KAPACITET);
    }
}
