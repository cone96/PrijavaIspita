package nemanjav.soa_b.repository;

import nemanjav.soa_b.entity.Ispit;
import org.springframework.data.jpa.domain.Specification;

// Dinamički filteri za listu ispita. Svaki filter vraća null predikat kad
// parametar nije zadat, pa Spring Data ne dodaje uslov u WHERE.
// U Delu A isto se radi sastavljanjem SQL stringa ("... WHERE ispitni_rok_id = ?").
public final class IspitSpecifications {

    private IspitSpecifications() {
    }

    // ?ispitniRokId=  ->  WHERE ispitni_rok_id = ? (bez JOIN-a, koristi se FK kolona)
    public static Specification<Ispit> uRoku(Integer ispitniRokId) {
        return (root, query, cb) -> (ispitniRokId == null)
                ? null
                : cb.equal(root.get("ispitniRok").get("id"), ispitniRokId);
    }
}
