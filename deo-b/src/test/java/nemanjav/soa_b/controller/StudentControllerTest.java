package nemanjav.soa_b.controller;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import nemanjav.soa_b.dto.PageDTO;
import nemanjav.soa_b.dto.StudentDTO;
import nemanjav.soa_b.exception.NotFoundException;
import nemanjav.soa_b.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Web sloj za studente: @WebMvcTest diže samo kontroler i
 * GlobalExceptionHandler, servis je zamenjen Mockito lažnjakom.
 * Putanje su bez /api jer MockMvc ne koristi context-path.
 */
@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StudentService studentService;

    private static final StudentDTO ANA = new StudentDTO(
            7, "Ana 368/2026", "Petrovic", "368/2026", new BigDecimal("5000.00"));

    @Test
    void insertVraca201ILocation() throws Exception {
        when(studentService.insert(any())).thenReturn(ANA);

        mvc.perform(post("/studenti").contentType(MediaType.APPLICATION_JSON).content("""
                        {"ime":"Ana 368/2026","prezime":"Petrovic","brInd":"368/2026","stanjeRacuna":5000.00}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/studenti/7")))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.stanjeRacuna").value(5000.00));
    }

    @Test
    void neispravnoTeloVraca400SaSvimPoljima() throws Exception {
        ResultActions r = mvc.perform(post("/studenti").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"ime":"","prezime":"X","brInd":"12345678901","stanjeRacuna":-5}
                        """));

        ocekujGresku(r, 400, "/studenti")
                .andExpect(jsonPath("$.message").value(containsString("ime je obavezno")))
                .andExpect(jsonPath("$.message").value(containsString("brInd sme imati najviše 10 znakova")))
                .andExpect(jsonPath("$.message").value(containsString("stanjeRacuna ne sme biti negativno")));

        // Validacija se dešava pre servisa.
        verifyNoInteractions(studentService);
    }

    @Test
    void losJsonVraca400() throws Exception {
        ocekujGresku(mvc.perform(post("/studenti").contentType(MediaType.APPLICATION_JSON)
                .content("{\"ime\": ")), 400, "/studenti");
    }

    @Test
    void nepostojeciStudentVraca404() throws Exception {
        when(studentService.getById(999)).thenThrow(new NotFoundException("Student ne postoji."));

        ocekujGresku(mvc.perform(get("/studenti/999")), 404, "/studenti/999")
                .andExpect(jsonPath("$.message").value("Student ne postoji."));
    }

    @Test
    void stranicaSaPodrazumevanimParametrima() throws Exception {
        when(studentService.getPage(any(Pageable.class)))
                .thenReturn(new PageDTO<>(List.of(ANA), 0, 20, 1, 1));

        mvc.perform(get("/studenti"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].brInd").value("368/2026"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void negativanPageIPrevelikSizeVracaju400() throws Exception {
        ocekujGresku(mvc.perform(get("/studenti").param("page", "-1")), 400, "/studenti")
                .andExpect(jsonPath("$.message").value(containsString("page")));

        ocekujGresku(mvc.perform(get("/studenti").param("size", "101")), 400, "/studenti")
                .andExpect(jsonPath("$.message").value(containsString("size")));

        verifyNoInteractions(studentService);
    }

    @Test
    void pageKojiNijeBrojVraca400() throws Exception {
        ocekujGresku(mvc.perform(get("/studenti").param("page", "abc")), 400, "/studenti");
    }

    // Ugovor greške: status, error, message, timestamp, path (+ ProblemDetail polja).
    static ResultActions ocekujGresku(ResultActions r, int status, String path) throws Exception {
        return r.andExpect(status().is(status))
                .andExpect(jsonPath("$.status").value(status))
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty())
                .andExpect(jsonPath("$.path").value(path));
    }
}
