package nemanjav.soa_b.config;

import nemanjav.soa_b.service.PrijavaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// Pri pokretanju ispisuje koja je verzija prijave aktivna (kao u Delu A),
// da se kod testa opterećenja vidi nad čim se meri. Posebna klasa (a ne @Bean
// u SoaBApplication) da je @WebMvcTest i @DataJpaTest ne bi učitavali.
@Component
public class PrijavaInfo implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(PrijavaInfo.class);

    private final PrijavaService prijavaService;
    private final String mode;
    private final int retries;
    private final String izolacija;

    public PrijavaInfo(PrijavaService prijavaService,
                       @Value("${prijava.mode:pessimistic}") String mode,
                       @Value("${prijava.retries:10}") int retries,
                       @Value("${spring.datasource.hikari.transaction-isolation:}") String izolacija) {
        this.prijavaService = prijavaService;
        this.mode = mode;
        this.retries = retries;
        this.izolacija = izolacija;
    }

    @Override
    public void run(ApplicationArguments args) {
        LOG.info("Prijava: režim={}{}, izolacija={}, servis={}",
                mode,
                "optimistic".equals(mode) ? ", ponovni pokušaji=" + retries : "",
                izolacija.isBlank() ? "podrazumevana (baza)" : izolacija,
                prijavaService.getClass().getSimpleName());
    }
}
