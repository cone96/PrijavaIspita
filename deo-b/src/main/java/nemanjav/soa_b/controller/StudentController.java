package nemanjav.soa_b.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import nemanjav.soa_b.dto.StudentDTO;
import nemanjav.soa_b.dto.StudentRequest;
import nemanjav.soa_b.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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

    @GetMapping
    public List<StudentDTO> getAll() {
        return studentService.getAll();
    }

    @GetMapping("/{id}")
    public StudentDTO getById(@PathVariable("id") int id) {
        return studentService.getById(id);
    }

    // 201 + Location: /api/studenti/{id}, kao u Delu A.
    @PostMapping
    public ResponseEntity<StudentDTO> insert(@Valid @RequestBody StudentRequest zahtev) {
        StudentDTO dto = studentService.insert(zahtev);
        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(dto.id()).toUri();
        return ResponseEntity.created(lokacija).body(dto);
    }

    @PutMapping("/{id}")
    public StudentDTO update(@PathVariable("id") int id,
                             @Valid @RequestBody StudentRequest zahtev) {
        return studentService.update(id, zahtev);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") int id) {
        studentService.delete(id);
    }
}
