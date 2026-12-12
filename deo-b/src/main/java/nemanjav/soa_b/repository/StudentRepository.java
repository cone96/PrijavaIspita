package nemanjav.soa_b.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import nemanjav.soa_b.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    // SELECT ... FROM student WHERE id = ? FOR UPDATE
    // (isto što getByIdForUpdate radi ručnim SQL-om u Delu A).
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Student s where s.id = :id")
    Optional<Student> findByIdForUpdate(@Param("id") int id);
}
