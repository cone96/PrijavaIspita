package nemanjav.soa_b.service;

import nemanjav.soa_b.dto.PrijavaDTO;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.entity.Student;
import nemanjav.soa_b.exception.NotFoundException;
import nemanjav.soa_b.repository.IspitRepository;
import nemanjav.soa_b.repository.PrijavaRepository;
import nemanjav.soa_b.repository.SalaRepository;
import nemanjav.soa_b.repository.StudentRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pesimističko zaključavanje: student i ispit se čitaju sa
 * {@code @Lock(PESSIMISTIC_WRITE)}, tj. SELECT ... FOR UPDATE, uvek istim
 * redosledom (student, pa ispit) da ne bi došlo do deadlock-a. Druga
 * transakcija koja hoće iste redove čeka na commit ove, pa sve provere
 * rade nad svežim podacima.
 *
 * Podrazumevana verzija (prijava.mode=pessimistic ili svojstvo nije zadato).
 */
@Service
@ConditionalOnProperty(name = "prijava.mode", havingValue = "pessimistic", matchIfMissing = true)
public class PessimisticPrijavaService extends AbstractPrijavaService {

    public PessimisticPrijavaService(StudentRepository studentRepository,
                                     IspitRepository ispitRepository,
                                     PrijavaRepository prijavaRepository,
                                     SalaRepository salaRepository) {
        super(studentRepository, ispitRepository, prijavaRepository, salaRepository);
    }

    @Override
    @Transactional
    public PrijavaDTO prijaviIspit(int studentId, int ispitId) {
        Student student = studentRepository.findByIdForUpdate(studentId)
                .orElseThrow(() -> new NotFoundException("Student ne postoji."));

        Ispit ispit = ispitRepository.findByIdForUpdate(ispitId)
                .orElseThrow(() -> new NotFoundException("Ispit ne postoji."));

        Provera provera = proveri(student, ispit);

        // Redovi su zaključani, pa je dovoljno promeniti entitete;
        // UPDATE student / UPDATE ispit Hibernate izvršava pri commit-u.
        student.zaduzi(NAKNADA);
        ispit.povecajBrojPrijavljenih();

        return PrijavaDTO.from(upisiPrijavu(student, ispit, provera));
    }
}
