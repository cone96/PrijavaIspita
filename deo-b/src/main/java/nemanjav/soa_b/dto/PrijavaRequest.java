package nemanjav.soa_b.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Telo zahteva za POST /prijave.
public record PrijavaRequest(

        @NotNull(message = "studentId je obavezan")
        @Positive(message = "studentId je obavezan")
        Integer studentId,

        @NotNull(message = "ispitId je obavezan")
        @Positive(message = "ispitId je obavezan")
        Integer ispitId) {
}
