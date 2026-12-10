package nemanjav.soa_b.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

// Telo zahteva za POST i PUT /studenti. Ograničenja prate dužine kolona u šemi,
// pa se neispravan unos odbija sa 400 pre nego što stigne do baze.
public record StudentRequest(

        @NotBlank(message = "ime je obavezno")
        @Size(max = 30, message = "ime može imati najviše 30 znakova")
        String ime,

        @NotBlank(message = "prezime je obavezno")
        @Size(max = 30, message = "prezime može imati najviše 30 znakova")
        String prezime,

        @NotBlank(message = "broj indeksa je obavezan")
        @Size(max = 10, message = "broj indeksa može imati najviše 10 znakova")
        String brInd,

        @NotNull(message = "stanje računa je obavezno")
        @DecimalMin(value = "0.00", message = "stanje računa ne može biti negativno")
        @Digits(integer = 8, fraction = 2, message = "stanje računa: najviše 8 cifara i 2 decimale")
        BigDecimal stanjeRacuna) {
}
