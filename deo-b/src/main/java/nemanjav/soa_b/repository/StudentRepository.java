package nemanjav.soa_b.repository;

import nemanjav.soa_b.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Integer> {
}
