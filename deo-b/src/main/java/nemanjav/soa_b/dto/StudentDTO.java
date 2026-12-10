package nemanjav.soa_b.dto;

import java.math.BigDecimal;
import nemanjav.soa_b.entity.Student;

// Odgovor API-ja; isti JSON kao StudentDTO u Delu A.
public record StudentDTO(
        Integer id,
        String ime,
        String prezime,
        String brInd,
        BigDecimal stanjeRacuna) {

    public static StudentDTO from(Student s) {
        return new StudentDTO(s.getId(), s.getIme(), s.getPrezime(),
                s.getBrInd(), s.getStanjeRacuna());
    }
}
