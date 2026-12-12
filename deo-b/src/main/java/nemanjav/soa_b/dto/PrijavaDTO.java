package nemanjav.soa_b.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import nemanjav.soa_b.entity.Prijava;
import nemanjav.soa_b.entity.StatusPrijave;

// Odgovor za prijavu i odjavu; isti JSON kao PrijavaDTO u Delu A.
public record PrijavaDTO(
        Integer id,
        Integer studentId,
        Integer ispitId,
        LocalDateTime datumPrijave,
        BigDecimal naknada,
        StatusPrijave statusPrijave,
        LocalDateTime datumOdjave,
        Integer salaId) {

    // Za student, ispit i salu čita se samo id (FK kolona), bez dodatnih SELECT-ova.
    public static PrijavaDTO from(Prijava p) {
        return new PrijavaDTO(
                p.getId(),
                p.getStudent().getId(),
                p.getIspit().getId(),
                p.getDatumPrijave(),
                p.getNaknada(),
                p.getStatusPrijave(),
                p.getDatumOdjave(),
                (p.getSala() != null) ? p.getSala().getId() : null);
    }
}
