package nemanjav.soa_b.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

// Telo zahteva za POST i PUT /ispiti. Poruke prate RequestValidator iz Dela A.
// Neispravan format termina (npr. "20.01.2027") ne stiže do validacije:
// Jackson ga odbije pri čitanju JSON-a, pa ide kao 400 iz GlobalExceptionHandler-a.
public record IspitRequest(

        @NotBlank(message = "naziv je obavezno")
        @Size(max = 50, message = "naziv sme imati najviše 50 znakova")
        String naziv,

        @NotNull(message = "termin je obavezan")
        LocalDateTime termin,

        @NotNull(message = "ispitniRokId je obavezan")
        @Positive(message = "ispitniRokId je obavezan")
        Integer ispitniRokId,

        @NotBlank(message = "nastavnik je obavezno")
        @Size(max = 60, message = "nastavnik sme imati najviše 60 znakova")
        String nastavnik,

        @NotEmpty(message = "saleIds mora imati bar jednu salu")
        List<@NotNull(message = "saleIds sadrži neispravan id")
             @Positive(message = "saleIds sadrži neispravan id") Integer> saleIds) {

    // Pravilo koje zavisi od cele liste ne može na pojedinačni element,
    // pa se proverava kao "getter" sa @AssertTrue.
    @JsonIgnore
    @AssertTrue(message = "saleIds sadrži duplikat")
    public boolean isSaleIdsBezDuplikata() {
        return saleIds == null || new HashSet<>(saleIds).size() == saleIds.size();
    }
}
