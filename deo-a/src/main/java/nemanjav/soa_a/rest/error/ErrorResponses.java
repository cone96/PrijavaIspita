package nemanjav.soa_a.rest.error;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.time.LocalDateTime;

// Pomoćna klasa: pravi odgovor sa greškom u jedinstvenom JSON formatu.
final class ErrorResponses {

    private ErrorResponses() {
    }

    static Response build(int status, String message, UriInfo uriInfo) {

        Response.Status s = Response.Status.fromStatusCode(status);
        String error = (s != null) ? s.getReasonPhrase() : "Error";

        String path = (uriInfo != null)
                ? uriInfo.getRequestUri().getPath()
                : null;

        ApiError body = new ApiError(
                status,
                error,
                message,
                LocalDateTime.now().toString(),
                path);

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }
}
