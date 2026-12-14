package nemanjav.soa_b.service;

import nemanjav.soa_b.dto.PageDTO;
import nemanjav.soa_b.dto.StudentDTO;
import nemanjav.soa_b.dto.StudentRequest;
import nemanjav.soa_b.entity.Student;
import nemanjav.soa_b.exception.ConflictException;
import nemanjav.soa_b.exception.NotFoundException;
import nemanjav.soa_b.repository.StudentRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CRUD nad studentima. Transakcije vodi Spring (@Transactional) umesto ručnog
 * setAutoCommit/commit/rollback iz Dela A. Servis vraća DTO, pa kontroler
 * ne dira entitete (open-in-view je isključen).
 */
@Service
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Jedna stranica studenata; SELECT ... LIMIT/OFFSET + SELECT COUNT(*) pravi Spring Data.
    public PageDTO<StudentDTO> getPage(Pageable pageable) {
        return PageDTO.from(studentRepository.findAll(pageable), StudentDTO::from);
    }

    public StudentDTO getById(int id) {
        return StudentDTO.from(findOrThrow(id));
    }

    @Transactional
    public StudentDTO insert(StudentRequest r) {
        // Jasna poruka umesto opšte greške baze; jedinstveni indeks nad br_ind
        // i dalje hvata istovremeni upis istog broja (1062 -> 409).
        if (studentRepository.existsByBrInd(r.brInd())) {
            throw new ConflictException("Student sa brojem indeksa " + r.brInd() + " već postoji.");
        }
        Student s = new Student(r.ime(), r.prezime(), r.brInd(), r.stanjeRacuna());
        // IDENTITY: INSERT se izvršava odmah, pa duplikat br_ind (1062) puca ovde.
        return StudentDTO.from(studentRepository.save(s));
    }

    @Transactional
    public StudentDTO update(int id, StudentRequest r) {
        Student s = findOrThrow(id);
        if (studentRepository.existsByBrIndAndIdNot(r.brInd(), id)) {
            throw new ConflictException("Student sa brojem indeksa " + r.brInd() + " već postoji.");
        }
        s.setIme(r.ime());
        s.setPrezime(r.prezime());
        s.setBrInd(r.brInd());
        s.setStanjeRacuna(r.stanjeRacuna());
        // Nema poziva save(): entitet je "managed", Hibernate sam pravi UPDATE
        // (dirty checking). flush() ga izvršava odmah, da greška ograničenja
        // nastane ovde, a ne tek pri commit-u.
        studentRepository.flush();
        return StudentDTO.from(s);
    }

    @Transactional
    public void delete(int id) {
        studentRepository.delete(findOrThrow(id));
        // Student sa prijavama: FK greška 1451 -> 409.
        studentRepository.flush();
    }

    private Student findOrThrow(int id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student ne postoji."));
    }
}
