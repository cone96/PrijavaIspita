package nemanjav.soa_b.controller;

import static nemanjav.soa_b.controller.StudentControllerTest.ocekujGresku;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import nemanjav.soa_b.dto.PrijavaDTO;
import nemanjav.soa_b.entity.StatusPrijave;
import nemanjav.soa_b.exception.ConflictException;
import nemanjav.soa_b.service.PrijavaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Web sloj za prijave: statusi 201/200/400/405/409 i format greške.
 * Kontroler zavisi samo od interfejsa PrijavaService, pa ne zna koja
 * verzija (none/pessimistic/optimistic) je aktivna.
 */
@WebMvcTest(PrijavaController.class)
class PrijavaControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PrijavaService prijavaService;

    private static final LocalDateTime SADA = LocalDateTime.of(2026, 12, 12, 10, 0);

    @Test
    void prijavaVraca201() throws Exception {
        when(prijavaService.prijaviIspit(3, 5)).thenReturn(new PrijavaDTO(
                11, 3, 5, SADA, new BigDecimal("1300.00"), StatusPrijave.PRIJAVLJEN, null, 1));

        mvc.perform(post("/prijave").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":3,\"ispitId\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusPrijave").value("PRIJAVLJEN"))
                .andExpect(jsonPath("$.naknada").value(1300.00))
                .andExpect(jsonPath("$.salaId").value(1));
    }

    @Test
    void bezIdjevaVraca400() throws Exception {
        ocekujGresku(mvc.perform(post("/prijave").contentType(MediaType.APPLICATION_JSON)
                .content("{}")), 400, "/prijave")
                .andExpect(jsonPath("$.message").value(containsString("studentId je obavezan")))
                .andExpect(jsonPath("$.message").value(containsString("ispitId je obavezan")));

        verifyNoInteractions(prijavaService);
    }

    @Test
    void poslovnoPraviloVraca409() throws Exception {
        when(prijavaService.prijaviIspit(3, 5))
                .thenThrow(new ConflictException("Sva mesta za ovaj ispit su popunjena."));

        ocekujGresku(mvc.perform(post("/prijave").contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentId\":3,\"ispitId\":5}")), 409, "/prijave")
                .andExpect(jsonPath("$.message").value("Sva mesta za ovaj ispit su popunjena."));
    }

    @Test
    void konfliktVerzijeVraca409SaRecjuIstovremenih() throws Exception {
        // Poruka mora da sadrži "istovremenih": po njoj LoadTestClient
        // razlikuje konflikte od poslovnih odbijanja.
        when(prijavaService.prijaviIspit(3, 5))
                .thenThrow(new ObjectOptimisticLockingFailureException("Student", 3));

        ocekujGresku(mvc.perform(post("/prijave").contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentId\":3,\"ispitId\":5}")), 409, "/prijave")
                .andExpect(jsonPath("$.message").value(containsString("istovremenih")));
    }

    @Test
    void odjavaVraca200() throws Exception {
        when(prijavaService.odjaviIspit(11)).thenReturn(new PrijavaDTO(
                11, 3, 5, SADA, new BigDecimal("1300.00"), StatusPrijave.ODJAVLJEN, SADA, 1));

        mvc.perform(delete("/prijave/11"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusPrijave").value("ODJAVLJEN"));
    }

    @Test
    void pogresnaMetodaVraca405() throws Exception {
        ocekujGresku(mvc.perform(put("/prijave").contentType(MediaType.APPLICATION_JSON)
                .content("{}")), 405, "/prijave");
    }
}
