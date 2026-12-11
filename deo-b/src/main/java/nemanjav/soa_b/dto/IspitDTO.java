package nemanjav.soa_b.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.entity.Sala;

// Odgovor API-ja; isti JSON kao IspitDTO u Delu A.
public record IspitDTO(
        Integer id,
        String naziv,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime termin,
        Integer ispitniRokId,
        String nastavnik,
        int brojPrijavljenih,
        List<Integer> saleIds) {

    // Očekuje da su sale već učitane (JOIN FETCH / @EntityGraph), inače bi
    // svaki ispit okinuo poseban SELECT (N+1).
    public static IspitDTO from(Ispit i) {
        return new IspitDTO(
                i.getId(),
                i.getNaziv(),
                i.getTermin(),
                // getId() na LAZY proxy-ju ne učitava rok, id je već u koloni ispitni_rok_id.
                i.getIspitniRok().getId(),
                i.getNastavnik(),
                i.getBrojPrijavljenih(),
                i.getSale().stream().map(Sala::getId).toList());
    }
}
