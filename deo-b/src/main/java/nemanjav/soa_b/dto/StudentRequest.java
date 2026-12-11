package nemanjav.soa_b.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

// Telo zahteva za POST i PUT /studenti. Ograničenja prate dužine kolona u šemi,
// a poruke su iste kao u RequestValidator-u Dela A (počinju imenom polja).
public record StudentRequest(

        @NotBlank(message = "ime je obavezno")
        @Size(max = 30, message = "ime sme imati najviše 30 znakova")
        String ime,

        @NotBlank(message = "prezime je obavezno")
        @Size(max = 30, message = "prezime sme imati najviše 30 znakova")
        String prezime,

        @NotBlank(message = "brInd je obavezno")
        @Size(max = 10, message = "brInd sme imati najviše 10 znakova")
        String brInd,

        @NotNull(message = "stanjeRacuna je obavezno")
        @DecimalMin(value = "0.00", message = "stanjeRacuna ne sme biti negativno")
        @Digits(integer = 8, fraction = 2,
                message = "stanjeRacuna sme imati najviše 8 cifara i 2 decimale")
        BigDecimal stanjeRacuna) {
}
