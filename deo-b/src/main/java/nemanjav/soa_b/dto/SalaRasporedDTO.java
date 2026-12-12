package nemanjav.soa_b.dto;

import java.util.List;

// Jedna sala u rasporedu: kapacitet, broj zauzetih mesta i studenti u njoj.
public record SalaRasporedDTO(
        int salaId,
        String oznaka,
        int kapacitet,
        int zauzeto,
        List<PrijavljeniStudentDTO> studenti) {
}
