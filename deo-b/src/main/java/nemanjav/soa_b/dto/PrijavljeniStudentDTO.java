package nemanjav.soa_b.dto;

import java.time.LocalDateTime;

// Jedan aktivno prijavljeni student; isti JSON kao u Delu A.
// Pravi se direktno u JPQL upitu ("select new ..."), bez učitavanja entiteta,
// zato su polja wrapper tipovi (Integer), kao rezultati upita.
public record PrijavljeniStudentDTO(
        Integer prijavaId,
        Integer studentId,
        String ime,
        String prezime,
        String brInd,
        Integer salaId,
        String salaOznaka,
        LocalDateTime datumPrijave) {
}
