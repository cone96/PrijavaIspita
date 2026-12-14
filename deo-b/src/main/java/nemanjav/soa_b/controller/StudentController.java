package nemanjav.soa_b.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import nemanjav.soa_b.dto.PageDTO;
import nemanjav.soa_b.dto.StudentDTO;
import nemanjav.soa_b.dto.StudentRequest;
import nemanjav.soa_b.service.StudentService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

// /api/studenti (prefiks /api dolazi iz server.servlet.context-path).
@RestController
@RequestMapping("/studenti")
@Tag(name = "Studenti")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // GET /api/studenti?page=&size=
    // @Min/@Max na parametrima pokreće ugrađenu validaciju metoda (Spring 6.1+),
    // a greška ide kao 400 kroz GlobalExceptionHandler.
    @Operation(summary = "Lista studenata, straničeno (page, size)")
    @GetMapping
    public PageDTO<StudentDTO> getAll(
            @RequestParam(name = "page", defaultValue = PageParams.DEFAULT_PAGE)
            @Min(value = 0, message = PageParams.PAGE_MSG) int page,
            @RequestParam(name = "size", defaultValue = PageParams.DEFAULT_SIZE)
            @Min(value = 1, message = PageParams.SIZE_MSG)
            @Max(value = PageParams.MAX_SIZE, message = PageParams.SIZE_MSG) int size) {

        return studentService.getPage(PageRequest.of(page, size, Sort.by("id")));
    }

    @Operation(summary = "Student po id-ju")
    @GetMapping("/{id}")
    public StudentDTO getById(@PathVariable("id") int id) {
        return studentService.getById(id);
    }

    // 201 + Location: /api/studenti/{id}, kao u Delu A.
    @Operation(summary = "Novi student")
    @PostMapping
    public ResponseEntity<StudentDTO> insert(@Valid @RequestBody StudentRequest zahtev) {
        StudentDTO dto = studentService.insert(zahtev);
        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(dto.id()).toUri();
        return ResponseEntity.created(lokacija).body(dto);
    }

    @Operation(summary = "Izmena studenta")
    @PutMapping("/{id}")
    public StudentDTO update(@PathVariable("id") int id,
                             @Valid @RequestBody StudentRequest zahtev) {
        return studentService.update(id, zahtev);
    }

    @Operation(summary = "Brisanje studenta (409 ako ima prijave)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") int id) {
        studentService.delete(id);
    }
}
