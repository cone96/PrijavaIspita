package nemanjav.soa_b.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import nemanjav.soa_b.dto.PrijavaDTO;
import nemanjav.soa_b.dto.PrijavaRequest;
import nemanjav.soa_b.service.PrijavaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// /api/prijave. Kontroler ne zna koja je verzija servisa aktivna;
// Spring ubacuje onu koju izabere prijava.mode.
@RestController
@RequestMapping("/prijave")
@Tag(name = "Prijave")
public class PrijavaController {

    private final PrijavaService prijavaService;

    public PrijavaController(PrijavaService prijavaService) {
        this.prijavaService = prijavaService;
    }

    // POST /api/prijave {studentId, ispitId} -> 201
    @Operation(summary = "Prijava ispita: naplata naknade i dodela sale (409 za kapacitet, sredstva, rok, limit, duplikat)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrijavaDTO prijaviIspit(@Valid @RequestBody PrijavaRequest zahtev) {
        return prijavaService.prijaviIspit(zahtev.studentId(), zahtev.ispitId());
    }

    // DELETE /api/prijave/{id} -> 200 sa prijavom u statusu ODJAVLJEN
    @Operation(summary = "Odjava ispita: povraćaj naknade, najkasnije 4 dana pre ispita")
    @DeleteMapping("/{id}")
    public PrijavaDTO odjaviIspit(@PathVariable("id") int id) {
        return prijavaService.odjaviIspit(id);
    }
}
