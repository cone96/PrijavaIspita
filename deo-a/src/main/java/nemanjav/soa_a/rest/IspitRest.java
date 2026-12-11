
package nemanjav.soa_a.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import nemanjav.soa_a.data.Ispit;
import nemanjav.soa_a.data.PageResult;
import nemanjav.soa_a.dto.IspitDTO;
import nemanjav.soa_a.dto.PageDTO;
import nemanjav.soa_a.service.IspitService;
import nemanjav.soa_a.service.RasporedService;

@Path("/ispiti")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class IspitRest {

    private final IspitService ispitService = new IspitService();
    private final RasporedService rasporedService = new RasporedService();

    // GET /ispiti?ispitniRokId=&page=&size=
    @GET
    public PageDTO<IspitDTO> getAll(
            @QueryParam("ispitniRokId") Integer ispitniRokId,
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size)
            throws SQLException {

        PageParams params = PageParams.of(page, size);

        PageResult<Ispit> rezultat = ispitService.getPage(
                ispitniRokId, params.page, params.size);

        List<IspitDTO> content = new ArrayList<>();

        for (Ispit ispit : rezultat.content()) {
            content.add(toDTO(ispit));
        }

        return new PageDTO<>(content, rezultat.page(), rezultat.size(),
                rezultat.totalElements(), rezultat.totalPages());
    }

    // GET /ispiti/{id}
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id) throws SQLException {

        Ispit ispit = ispitService.getById(id);

        if (ispit == null) {
            throw new NotFoundException("Ispit ne postoji.");
        }

        return Response.ok(toDTO(ispit)).build();
    }

    // POST /ispiti
    @POST
    public Response insert(IspitDTO dto) throws SQLException {

        RequestValidator.validate(dto);

        Ispit ispit = toIspit(dto);

        ispit.setBrojPrijavljenih(0);

        ispitService.insert(ispit);

        return Response.status(Response.Status.CREATED)
                .entity(toDTO(ispit))
                .build();
    }

    // PUT /ispiti/{id}
    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") int id,
                           IspitDTO dto) throws SQLException {

        RequestValidator.validate(dto);

        Ispit ispit = toIspit(dto);
        ispit.setId(id);

        boolean izmenjen = ispitService.update(ispit);

        if (!izmenjen) {
            throw new NotFoundException("Ispit ne postoji.");
        }

        Ispit izmenjeniIspit = ispitService.getById(id);

        return Response.ok(toDTO(izmenjeniIspit)).build();
    }

    // DELETE /ispiti/{id}
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") int id) throws SQLException {

        boolean obrisan = ispitService.delete(id);

        if (!obrisan) {
            throw new NotFoundException("Ispit ne postoji.");
        }

        return Response.noContent().build();
    }

    // GET /ispiti/{id}/raspored
    @GET
    @Path("/{id}/raspored")
    public Response getRaspored(@PathParam("id") int id) throws SQLException {

        return Response.ok(rasporedService.getRaspored(id)).build();
    }

    // GET /ispiti/{id}/prijavljeni
    @GET
    @Path("/{id}/prijavljeni")
    public Response getPrijavljeni(@PathParam("id") int id)
            throws SQLException {

        return Response.ok(rasporedService.getPrijavljeni(id)).build();
    }

    // Konverzija Ispit -> IspitDTO
    private IspitDTO toDTO(Ispit ispit) {

        return new IspitDTO(
                ispit.getId(),
                ispit.getNaziv(),
                ispit.getTermin().toString(),
                ispit.getIspitniRokId(),
                ispit.getNastavnik(),
                ispit.getBrojPrijavljenih(),
                ispit.getSaleIds()
        );
    }

    // Konverzija IspitDTO -> Ispit
    private Ispit toIspit(IspitDTO dto) {

        Ispit ispit = new Ispit();

        ispit.setNaziv(dto.getNaziv());
        ispit.setTermin(LocalDateTime.parse(dto.getTermin()));
        ispit.setIspitniRokId(dto.getIspitniRokId());
        ispit.setNastavnik(dto.getNastavnik());
        ispit.setSaleIds(dto.getSaleIds());

        ispit.setBrojPrijavljenih(0);

        return ispit;
    }
}
