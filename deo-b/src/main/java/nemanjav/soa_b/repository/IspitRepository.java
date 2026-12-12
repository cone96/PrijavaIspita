package nemanjav.soa_b.repository;

import jakarta.persistence.LockModeType;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import nemanjav.soa_b.entity.Ispit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// JpaSpecificationExecutor daje findAll(Specification, Pageable) za listu sa filterom.
public interface IspitRepository extends JpaRepository<Ispit, Integer>,
        JpaSpecificationExecutor<Ispit> {

    // SELECT ... FROM ispit WHERE id = ? FOR UPDATE
    // Bez sala: FOR UPDATE nad JOIN-om bi zaključao i redove u ispit_sala i sala.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Ispit i where i.id = :id")
    Optional<Ispit> findByIdForUpdate(@Param("id") int id);

    // Samo za verziju "none": kao setBrojPrijavljenih u Delu A (bez provere verzije).
    @Modifying
    @Query("update Ispit i set i.brojPrijavljenih = :broj where i.id = :id")
    int setBrojPrijavljenih(@Param("id") int id, @Param("broj") int broj);

    // Jedan ispit zajedno sa salama (LEFT JOIN u istom SELECT-u).
    // Deo imena "WithSale" Spring Data ignoriše; upit je i dalje "po id-ju".
    @EntityGraph(attributePaths = "sale")
    Optional<Ispit> findWithSaleById(Integer id);

    // Rešenje N+1 za listu: posle upita za stranicu, sale za SVE ispite sa te
    // stranice učitavaju se jednim upitom. JOIN FETCH se ne stavlja direktno u
    // upit sa straničenjem, jer bi Hibernate tada LIMIT radio u memoriji
    // (upozorenje HHH90003004), a ne u bazi.
    @Query("select distinct i from Ispit i left join fetch i.sale where i.id in :ids")
    List<Ispit> fetchSale(@Param("ids") Collection<Integer> ids);
}
