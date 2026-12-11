package nemanjav.soa_a.rest;

import jakarta.ws.rs.BadRequestException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import nemanjav.soa_a.dto.IspitDTO;
import nemanjav.soa_a.dto.PrijavaDTO;
import nemanjav.soa_a.dto.StudentDTO;

/**
 * Ručna provera ulaza (Deo A nema Bean Validation). Skuplja sve greške i
 * baca jedan BadRequestException (400) koji ExceptionMapper pretvara u
 * jedinstveni JSON. Ograničenja dužine prate kolone u šemi.
 */
public final class RequestValidator {

    private static final BigDecimal MAX_STANJE = new BigDecimal("99999999.99");

    private RequestValidator() {
    }

    public static void validate(StudentDTO dto) {
        List<String> greske = new ArrayList<>();

        if (dto == null) {
            throw new BadRequestException("Telo zahteva je obavezno.");
        }

        tekst(greske, "ime", dto.getIme(), 30);
        tekst(greske, "prezime", dto.getPrezime(), 30);
        tekst(greske, "brInd", dto.getBrInd(), 10);

        BigDecimal stanje = dto.getStanjeRacuna();

        if (stanje == null) {
            greske.add("stanjeRacuna je obavezno");
        } else if (stanje.signum() < 0) {
            greske.add("stanjeRacuna ne sme biti negativno");
        } else if (stanje.compareTo(MAX_STANJE) > 0) {
            greske.add("stanjeRacuna je prevelik iznos");
        } else if (stanje.stripTrailingZeros().scale() > 2) {
            greske.add("stanjeRacuna sme imati najviše 2 decimale");
        }

        baciAkoIma(greske);
    }

    public static void validate(IspitDTO dto) {
        List<String> greske = new ArrayList<>();

        if (dto == null) {
            throw new BadRequestException("Telo zahteva je obavezno.");
        }

        tekst(greske, "naziv", dto.getNaziv(), 50);
        tekst(greske, "nastavnik", dto.getNastavnik(), 60);

        if (dto.getTermin() == null || dto.getTermin().isBlank()) {
            greske.add("termin je obavezan");
        } else {
            try {
                LocalDateTime.parse(dto.getTermin());
            } catch (DateTimeParseException e) {
                greske.add("termin mora biti oblika yyyy-MM-ddTHH:mm:ss");
            }
        }

        if (dto.getIspitniRokId() <= 0) {
            greske.add("ispitniRokId je obavezan");
        }

        List<Integer> sale = dto.getSaleIds();

        if (sale == null || sale.isEmpty()) {
            greske.add("saleIds mora imati bar jednu salu");
        } else {
            Set<Integer> videne = new HashSet<>();

            for (Integer sala : sale) {
                if (sala == null || sala <= 0) {
                    greske.add("saleIds sadrži neispravan id");
                    break;
                }
                if (!videne.add(sala)) {
                    greske.add("saleIds sadrži duplikat (" + sala + ")");
                    break;
                }
            }
        }

        baciAkoIma(greske);
    }

    public static void validate(PrijavaDTO dto) {
        List<String> greske = new ArrayList<>();

        if (dto == null) {
            throw new BadRequestException("Telo zahteva je obavezno.");
        }

        if (dto.getStudentId() <= 0) {
            greske.add("studentId je obavezan");
        }

        if (dto.getIspitId() <= 0) {
            greske.add("ispitId je obavezan");
        }

        baciAkoIma(greske);
    }

    private static void tekst(List<String> greske, String polje,
                              String vrednost, int maxDuzina) {
        if (vrednost == null || vrednost.isBlank()) {
            greske.add(polje + " je obavezno");
        } else if (vrednost.length() > maxDuzina) {
            greske.add(polje + " sme imati najviše " + maxDuzina + " znakova");
        }
    }

    private static void baciAkoIma(List<String> greske) {
        if (!greske.isEmpty()) {
            throw new BadRequestException(
                    "Neispravan zahtev: " + String.join("; ", greske) + ".");
        }
    }
}
