package nemanjav.soa_b.repository;

import nemanjav.soa_b.entity.Ispit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

// JpaSpecificationExecutor omogućava dinamičke filtere (Specification) uz Pageable,
// koristi se u koraku sa listom ispita (?ispitniRokId=).
public interface IspitRepository extends JpaRepository<Ispit, Integer>,
        JpaSpecificationExecutor<Ispit> {
}
