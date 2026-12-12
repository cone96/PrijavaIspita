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
 * Verzija BEZ zaštite (prijava.mode=none), služi samo za poređenje.
 *
 * Student i ispit se čitaju običnim SELECT-om, a nove vrednosti se računaju
 * u Javi i upisuju JPQL bulk UPDATE-om. Dve istovremene transakcije pročitaju
 * isto stanje i obe upišu svoj rezultat, pa se jedna izmena izgubi.
 *
 * Zašto ne dirty checking: entiteti imaju @Version, pa bi Hibernate drugi
 * UPDATE odbio (OptimisticLockException) i greška se ne bi videla, tj. ovo
 * bi zapravo bila optimistička verzija.
 */
@Service
@ConditionalOnProperty(name = "prijava.mode", havingValue = "none")
public class NoLockPrijavaService extends AbstractPrijavaService {

    public NoLockPrijavaService(StudentRepository studentRepository,
                                IspitRepository ispitRepository,
                                PrijavaRepository prijavaRepository,
                                SalaRepository salaRepository) {
        super(studentRepository, ispitRepository, prijavaRepository, salaRepository);
    }

    @Override
    @Transactional
    public PrijavaDTO prijaviIspit(int studentId, int ispitId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student ne postoji."));

        Ispit ispit = ispitRepository.findById(ispitId)
                .orElseThrow(() -> new NotFoundException("Ispit ne postoji."));

        Provera provera = proveri(student, ispit);

        // Nova vrednost se računa iz podatka koji je u međuvremenu mogao
        // da postane zastareo.
        studentRepository.setStanjeRacuna(studentId,
                student.getStanjeRacuna().subtract(NAKNADA));

        ispitRepository.setBrojPrijavljenih(ispitId,
                ispit.getBrojPrijavljenih() + 1);

        return PrijavaDTO.from(upisiPrijavu(student, ispit, provera));
    }
}
