package nemanjav.soa_a.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.time.format.DateTimeFormatter;
import nemanjav.soa_a.data.Prijava;
import nemanjav.soa_a.dto.PrijavaDTO;
import nemanjav.soa_a.service.PrijavaService;
import nemanjav.soa_a.service.PrijavaServiceFactory;

@Path("/prijave")
@Consumes(MediaType.APPLICATION_JSON)
public class PrijavaRest {

    private final PrijavaService prijavaService =
            PrijavaServiceFactory.get();

    @POST
    public Response prijaviIspit(PrijavaDTO dto) throws Exception {

        RequestValidator.validate(dto);

        Prijava prijava = prijavaService.prijaviIspit(
                dto.getStudentId(),
                dto.getIspitId()
        );

        return Response.status(Response.Status.CREATED)
                .entity(toDTO(prijava))
                .build();
    }

    @DELETE
    @Path("/{id}")
    public Response odjaviIspit(@PathParam("id") int id) throws Exception {

        Prijava prijava = prijavaService.odjaviIspit(id);

        return Response.ok(toDTO(prijava)).build();
    }

    private PrijavaDTO toDTO(Prijava prijava) {

        DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        String datumPrijave = prijava.getDatumPrijave()
                .format(formatter);

        String datumOdjave = null;

        if (prijava.getDatumOdjave() != null) {
            datumOdjave = prijava.getDatumOdjave()
                    .format(formatter);
        }

        return new PrijavaDTO(
                prijava.getId(),
                prijava.getStudentId(),
                prijava.getIspitId(),
                datumPrijave,
                prijava.getNaknada(),
                prijava.getStatusPrijave(),
                datumOdjave,
                prijava.getSalaId()
        );
    }
}