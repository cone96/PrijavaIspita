package nemanjav.soa_a.rest.error;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

// Neispravan JSON u telu zahteva (loša sintaksa, pogrešan tip polja...).
@Provider
public class JsonExceptionMapper
        implements ExceptionMapper<JsonProcessingException> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(JsonProcessingException e) {
        return ErrorResponses.build(400,
                "Neispravan JSON u telu zahteva.",
                uriInfo);
    }
}
