package nemanjav.soa_a.dto;

import java.util.List;

public record ListaPrijavljenihDTO(
        int ispitId,
        String naziv,
        String termin,
        String nastavnik,
        int ukupnoPrijavljenih,
        List<PrijavljeniStudentDTO> studenti) {
}
