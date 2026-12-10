package nemanjav.soa_a.dto;

import java.util.List;

public record SalaRasporedDTO(
        int salaId,
        String oznaka,
        int kapacitet,
        int zauzeto,
        List<PrijavljeniStudentDTO> studenti) {
}
