package nemanjav.soa_b.repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.Optional;
import nemanjav.soa_b.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    // Izvedeni upiti: Spring Data pravi SQL iz imena metode.
    //   existsByBrInd            -> SELECT ... WHERE br_ind = ? LIMIT 1
    //   existsByBrIndAndIdNot    -> SELECT ... WHERE br_ind = ? AND id <> ? LIMIT 1
    boolean existsByBrInd(String brInd);

    boolean existsByBrIndAndIdNot(String brInd, Integer id);

    // SELECT ... FROM student WHERE id = ? FOR UPDATE
    // (isto što getByIdForUpdate radi ručnim SQL-om u Delu A).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Student s where s.id = :id")
    Optional<Student> findByIdForUpdate(@Param("id") int id);

    // Samo za verziju "none": upisuje vrednost izračunatu u Javi, bez provere
    // i bez uvećanja verzije (JPQL bulk UPDATE zaobilazi @Version), kao
    // setStanjeRacuna u Delu A. Tako se vidi izgubljena izmena (lost update).
    @Modifying
    @Query("update Student s set s.stanjeRacuna = :stanje where s.id = :id")
    int setStanjeRacuna(@Param("id") int id, @Param("stanje") BigDecimal stanje);
}
