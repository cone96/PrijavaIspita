package nemanjav.soa_b.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import nemanjav.soa_b.dto.IspitDTO;
import nemanjav.soa_b.dto.IspitRequest;
import nemanjav.soa_b.dto.ListaPrijavljenihDTO;
import nemanjav.soa_b.dto.PageDTO;
import nemanjav.soa_b.dto.RasporedDTO;
import nemanjav.soa_b.service.IspitService;
import nemanjav.soa_b.service.RasporedService;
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

// /api/ispiti: CRUD, raspored po salama i spisak prijavljenih.
@RestController
@RequestMapping("/ispiti")
@Tag(name = "Ispiti")
public class IspitController {

    private final IspitService ispitService;
    private final RasporedService rasporedService;

    public IspitController(IspitService ispitService, RasporedService rasporedService) {
        this.ispitService = ispitService;
        this.rasporedService = rasporedService;
    }

    // GET /api/ispiti?ispitniRokId=&page=&size=
    @Operation(summary = "Lista ispita, filter po roku (ispitniRokId), straničeno")
    @GetMapping
    public PageDTO<IspitDTO> getAll(
            @RequestParam(name = "ispitniRokId", required = false) Integer ispitniRokId,
            @RequestParam(name = "page", defaultValue = PageParams.DEFAULT_PAGE)
            @Min(value = 0, message = PageParams.PAGE_MSG) int page,
            @RequestParam(name = "size", defaultValue = PageParams.DEFAULT_SIZE)
            @Min(value = 1, message = PageParams.SIZE_MSG)
            @Max(value = PageParams.MAX_SIZE, message = PageParams.SIZE_MSG) int size) {

        return ispitService.getPage(ispitniRokId, PageRequest.of(page, size, Sort.by("id")));
    }

    @Operation(summary = "Ispit po id-ju, sa salama")
    @GetMapping("/{id}")
    public IspitDTO getById(@PathVariable("id") int id) {
        return ispitService.getById(id);
    }

    @Operation(summary = "Novi ispit sa salama")
    @PostMapping
    public ResponseEntity<IspitDTO> insert(@Valid @RequestBody IspitRequest zahtev) {
        IspitDTO dto = ispitService.insert(zahtev);
        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(dto.id()).toUri();
        return ResponseEntity.created(lokacija).body(dto);
    }

    @Operation(summary = "Izmena ispita i njegovih sala")
    @PutMapping("/{id}")
    public IspitDTO update(@PathVariable("id") int id,
                           @Valid @RequestBody IspitRequest zahtev) {
        return ispitService.update(id, zahtev);
    }

    @Operation(summary = "Brisanje ispita (409 ako ima prijave)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") int id) {
        ispitService.delete(id);
    }

    // GET /api/ispiti/{id}/raspored
    @Operation(summary = "Raspored prijavljenih po salama")
    @GetMapping("/{id}/raspored")
    public RasporedDTO getRaspored(@PathVariable("id") int id) {
        return rasporedService.getRaspored(id);
    }

    // GET /api/ispiti/{id}/prijavljeni
    @Operation(summary = "Lista prijavljenih studenata za nastavnika")
    @GetMapping("/{id}/prijavljeni")
    public ListaPrijavljenihDTO getPrijavljeni(@PathVariable("id") int id) {
        return rasporedService.getPrijavljeni(id);
    }
}
