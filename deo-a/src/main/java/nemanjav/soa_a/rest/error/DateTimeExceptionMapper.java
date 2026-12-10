package nemanjav.soa_a.rest.error;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.time.format.DateTimeParseException;

// Neispravan datum ili vreme (očekivan format: 2027-01-20T10:00:00).
@Provider
public class DateTimeExceptionMapper
        implements ExceptionMapper<DateTimeParseException> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(DateTimeParseException e) {
        return ErrorResponses.build(400,
                "Neispravan format datuma ili vremena "
                        + "(očekuje se npr. 2027-01-20T10:00:00).",
                uriInfo);
    }
}
