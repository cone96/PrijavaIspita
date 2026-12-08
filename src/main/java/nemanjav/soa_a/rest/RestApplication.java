package nemanjav.soa_a.rest;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/api")
public class RestApplication extends ResourceConfig {

    public RestApplication() {
        // Pronalazi resurse i ExceptionMapper-e (paket rest.error).
        packages("nemanjav.soa_a.rest");

        // Isključuje Jersey-jeve podrazumevane mapere za Jackson greške,
        // da bi nezavisno od njih važio naš JsonExceptionMapper.
        register(JacksonFeature.withoutExceptionMappers());
    }
}
