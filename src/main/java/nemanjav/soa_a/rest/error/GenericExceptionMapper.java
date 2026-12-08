package nemanjav.soa_a.rest.error;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

// Sve što nije obrađeno drugde: 500 bez curenja internih detalja.
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG =
            Logger.getLogger(GenericExceptionMapper.class.getName());

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable e) {
        LOG.log(Level.SEVERE, "Neočekivana greška", e);

        return ErrorResponses.build(500,
                "Došlo je do neočekivane greške na serveru.",
                uriInfo);
    }
}
