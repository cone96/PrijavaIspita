package nemanjav.soa_a.rest.error;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

// Poslovne greške iz servisnog sloja (400, 404, 409) i greške samog Jersey-ja
// (nepoznata putanja, nedozvoljena metoda...).
@Provider
public class WebApplicationExceptionMapper
        implements ExceptionMapper<WebApplicationException> {

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(WebApplicationException e) {

        int status = e.getResponse().getStatus();
        String message = e.getMessage();

        // Jersey-jeve interne poruke ("HTTP 404 Not Found") zamenjujemo opisom.
        if (message == null || message.startsWith("HTTP ")) {
            message = switch (status) {
                case 404 -> "Traženi resurs ne postoji.";
                case 405 -> "HTTP metoda nije dozvoljena za ovaj resurs.";
                case 415 -> "Tip sadržaja nije podržan (očekuje se JSON).";
                default -> "Zahtev nije moguće izvršiti.";
            };
        }

        return ErrorResponses.build(status, message, uriInfo);
    }
}
