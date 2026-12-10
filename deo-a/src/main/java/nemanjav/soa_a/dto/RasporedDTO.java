package nemanjav.soa_a.dto;

import java.util.List;

public record RasporedDTO(
        int ispitId,
        String naziv,
        String termin,
        String nastavnik,
        int ukupanKapacitet,
        int ukupnoPrijavljenih,
        List<SalaRasporedDTO> sale) {
}
