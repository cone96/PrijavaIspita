/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nemanjav.soa_a.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import nemanjav.soa_a.data.PageResult;
import nemanjav.soa_a.data.Student;
import nemanjav.soa_a.dto.PageDTO;
import nemanjav.soa_a.dto.StudentDTO;
import nemanjav.soa_a.service.StudentService;

/**
 *
 * @author nemvel
 */
@Path("/studenti")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StudentRest {

    private final StudentService studentService = new StudentService();

    // GET /api/studenti?page=&size=
    @GET
    public PageDTO<StudentDTO> getAll(@QueryParam("page") Integer page,
                                      @QueryParam("size") Integer size)
            throws SQLException {

        PageParams params = PageParams.of(page, size);

        PageResult<Student> rezultat =
                studentService.getPage(params.page, params.size);

        List<StudentDTO> content = new ArrayList<>();

        for (Student student : rezultat.content()) {
            content.add(toDTO(student));
        }

        return new PageDTO<>(content, rezultat.page(), rezultat.size(),
                rezultat.totalElements(), rezultat.totalPages());
    }

    // GET /api/studenti/{id}
    @GET
    @Path("/{id}")
    public Response getById(@PathParam("id") int id)
            throws SQLException {

        Student student = studentService.getById(id);

        if (student == null) {
            throw new NotFoundException("Student ne postoji.");
        }

        return Response.ok(toDTO(student)).build();
    }

    // POST /api/studenti
    @POST
    public Response insert(StudentDTO dto) throws SQLException {

        RequestValidator.validate(dto);

        Student student = toStudent(dto);

        studentService.insert(student);

        return Response.created(
                UriBuilder.fromResource(StudentRest.class)
                        .path("{id}")
                        .build(student.getId())
        ).entity(toDTO(student)).build();
    }

    // PUT /api/studenti/{id}
    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") int id, StudentDTO dto)
            throws SQLException {

        RequestValidator.validate(dto);

        Student student = toStudent(dto);
        student.setId(id);

        boolean izmenjen = studentService.update(student);

        if (!izmenjen) {
            throw new NotFoundException("Student ne postoji.");
        }

        return Response.ok(toDTO(student)).build();
    }

    // DELETE /api/studenti/{id}
    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") int id)
            throws SQLException {

        boolean obrisan = studentService.delete(id);

        if (!obrisan) {
            throw new NotFoundException("Student ne postoji.");
        }

        return Response.noContent().build();
    }

    // Konverzija Student -> StudentDTO
    private StudentDTO toDTO(Student student) {

        return new StudentDTO(
                student.getId(),
                student.getIme(),
                student.getPrezime(),
                student.getBrInd(),
                student.getStanjeRacuna()
        );
    }

    // Konverzija StudentDTO -> Student
    private Student toStudent(StudentDTO dto) {

        return new Student(
                dto.getIme(),
                dto.getPrezime(),
                dto.getBrInd(),
                dto.getStanjeRacuna()
        );
    }
}
