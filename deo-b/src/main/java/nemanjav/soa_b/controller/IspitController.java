package nemanjav.soa_b.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import nemanjav.soa_b.dto.IspitDTO;
import nemanjav.soa_b.dto.IspitRequest;
import nemanjav.soa_b.dto.PageDTO;
import nemanjav.soa_b.service.IspitService;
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

// /api/ispiti. Raspored i spisak prijavljenih dolaze u kasnijem koraku.
@RestController
@RequestMapping("/ispiti")
@Tag(name = "Ispiti")
public class IspitController {

    private final IspitService ispitService;

    public IspitController(IspitService ispitService) {
        this.ispitService = ispitService;
    }

    // GET /api/ispiti?ispitniRokId=&page=&size=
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

    @GetMapping("/{id}")
    public IspitDTO getById(@PathVariable("id") int id) {
        return ispitService.getById(id);
    }

    @PostMapping
    public ResponseEntity<IspitDTO> insert(@Valid @RequestBody IspitRequest zahtev) {
        IspitDTO dto = ispitService.insert(zahtev);
        URI lokacija = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(dto.id()).toUri();
        return ResponseEntity.created(lokacija).body(dto);
    }

    @PutMapping("/{id}")
    public IspitDTO update(@PathVariable("id") int id,
                           @Valid @RequestBody IspitRequest zahtev) {
        return ispitService.update(id, zahtev);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") int id) {
        ispitService.delete(id);
    }
}
