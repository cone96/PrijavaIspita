package nemanjav.soa_b;

import nemanjav.soa_b.service.PrijavaService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Ulazna tačka Dela B (Spring Boot 3 + JPA).
 */
@SpringBootApplication
public class SoaBApplication {

    private static final Logger LOG = LoggerFactory.getLogger(SoaBApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(SoaBApplication.class, args);
    }

    // Pri pokretanju ispisuje koja je verzija prijave aktivna (kao u Delu A),
    // da se kod testa opterećenja vidi nad čim se meri.
    @Bean
    ApplicationRunner prijavaInfo(
            PrijavaService prijavaService,
            @Value("${prijava.mode:pessimistic}") String mode,
            @Value("${prijava.retries:10}") int retries,
            @Value("${spring.datasource.hikari.transaction-isolation:}") String izolacija) {

        return args -> LOG.info("Prijava: režim={}{}, izolacija={}, servis={}",
                mode,
                "optimistic".equals(mode) ? ", ponovni pokušaji=" + retries : "",
                izolacija.isBlank() ? "podrazumevana (baza)" : izolacija,
                prijavaService.getClass().getSimpleName());
    }
}
