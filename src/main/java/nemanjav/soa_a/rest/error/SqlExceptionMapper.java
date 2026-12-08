package nemanjav.soa_a.rest.error;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

// Greške baze: ograničenja se prevode u 400/409, ostalo je 500.
@Provider
public class SqlExceptionMapper implements ExceptionMapper<SQLException> {

    private static final Logger LOG =
            Logger.getLogger(SqlExceptionMapper.class.getName());

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(SQLException e) {

        switch (e.getErrorCode()) {
            case 1062:  // duplicate entry (UNIQUE)
                return ErrorResponses.build(409,
                        "Vrednost već postoji (povreda jedinstvenosti).",
                        uriInfo);

            case 1451:  // brisanje reda na koji se drugi redovi oslanjaju
                return ErrorResponses.build(409,
                        "Resurs se ne može obrisati jer postoje povezani zapisi.",
                        uriInfo);

            case 1452:  // strani ključ pokazuje na nepostojeći red
                return ErrorResponses.build(400,
                        "Referencirani resurs ne postoji.",
                        uriInfo);

            case 1048:  // NOT NULL kolona
            case 1364:  // polje bez podrazumevane vrednosti
                return ErrorResponses.build(400,
                        "Obavezno polje nedostaje.",
                        uriInfo);

            case 1406:  // vrednost predugačka za kolonu
                return ErrorResponses.build(400,
                        "Vrednost polja je predugačka.",
                        uriInfo);

            case 1213:  // deadlock
            case 1205:  // lock wait timeout
                // Beleži se da se u testu konkurentnosti vidi koliko je
                // odbijenih zahteva posledica deadlock-a, a ne poslovnog pravila.
                LOG.log(Level.WARNING, "Deadlock ili lock wait timeout: {0}",
                        e.getMessage());
                return ErrorResponses.build(409,
                        "Konflikt istovremenih transakcija, pokušajte ponovo.",
                        uriInfo);

            default:
                LOG.log(Level.SEVERE, "Greška baze podataka", e);
                return ErrorResponses.build(500,
                        "Došlo je do greške u radu sa bazom podataka.",
                        uriInfo);
        }
    }
}
