package nemanjav.soa_b.dto;

import java.time.LocalDateTime;
import java.util.List;

// GET /ispiti/{id}/raspored; isti JSON kao u Delu A.
public record RasporedDTO(
        int ispitId,
        String naziv,
        LocalDateTime termin,
        String nastavnik,
        int ukupanKapacitet,
        int ukupnoPrijavljenih,
        List<SalaRasporedDTO> sale) {
}
