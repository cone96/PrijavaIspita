package nemanjav.soa_b.dto;

import java.time.LocalDateTime;
import java.util.List;

// GET /ispiti/{id}/prijavljeni (spisak za nastavnika); isti JSON kao u Delu A.
public record ListaPrijavljenihDTO(
        int ispitId,
        String naziv,
        LocalDateTime termin,
        String nastavnik,
        int ukupnoPrijavljenih,
        List<PrijavljeniStudentDTO> studenti) {
}
