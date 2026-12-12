package nemanjav.soa_b.service;

import java.util.concurrent.ThreadLocalRandom;
import nemanjav.soa_b.dto.PrijavaDTO;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.entity.Student;
import nemanjav.soa_b.exception.NotFoundException;
import nemanjav.soa_b.repository.IspitRepository;
import nemanjav.soa_b.repository.PrijavaRepository;
import nemanjav.soa_b.repository.SalaRepository;
import nemanjav.soa_b.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Optimističko zaključavanje (prijava.mode=optimistic) preko @Version.
 *
 * Čitanje je bez zaključavanja. Pri upisu Hibernate pravi
 * UPDATE ... SET ..., version = version + 1 WHERE id = ? AND version = ?;
 * ako je red u međuvremenu izmenjen, menja se 0 redova i Spring baca
 * OptimisticLockingFailureException. Cela transakcija se tada ponavlja,
 * najviše prijava.retries puta (podrazumevano 10), sa kratkom pauzom.
 */
@Service
@ConditionalOnProperty(name = "prijava.mode", havingValue = "optimistic")
public class OptimisticPrijavaService extends AbstractPrijavaService {

    // Ponavljanje mora biti VAN transakcije (svaki pokušaj je nova transakcija
    // sa svežim podacima). @Transactional na pomoćnoj metodi iste klase ne bi
    // radio, jer poziv unutar klase ne prolazi kroz Spring proxy; zato se
    // transakcija otvara programski, preko TransactionTemplate.
    private final TransactionTemplate transakcija;
    private final int ponovniPokusaji;

    public OptimisticPrijavaService(StudentRepository studentRepository,
                                    IspitRepository ispitRepository,
                                    PrijavaRepository prijavaRepository,
                                    SalaRepository salaRepository,
                                    TransactionTemplate transakcija,
                                    @Value("${prijava.retries:10}") int ponovniPokusaji) {
        super(studentRepository, ispitRepository, prijavaRepository, salaRepository);
        this.transakcija = transakcija;
        this.ponovniPokusaji = Math.max(0, ponovniPokusaji);
    }

    @Override
    public PrijavaDTO prijaviIspit(int studentId, int ispitId) {
        for (int pokusaj = 0; ; pokusaj++) {
            try {
                return transakcija.execute(status -> prijaviUTransakciji(studentId, ispitId));

            } catch (OptimisticLockingFailureException e) {
                if (pokusaj >= ponovniPokusaji) {
                    throw e;    // 409 iz GlobalExceptionHandler-a
                }
                pauza(pokusaj);
            }
        }
    }

    private PrijavaDTO prijaviUTransakciji(int studentId, int ispitId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student ne postoji."));

        Ispit ispit = ispitRepository.findById(ispitId)
                .orElseThrow(() -> new NotFoundException("Ispit ne postoji."));

        Provera provera = proveri(student, ispit);

        // flush() posle svake izmene: UPDATE-i idu odmah, istim redosledom kao
        // u Delu A (student, pa ispit) i PRE INSERT-a prijave. Bez toga bi
        // INSERT (IDENTITY) otišao prvi i preko FK uzeo deljeni lock na redove
        // studenta i ispita, pa bi dve transakcije pri UPDATE-u mogle da
        // uđu u deadlock umesto u čist konflikt verzije.
        student.zaduzi(NAKNADA);
        studentRepository.flush();

        ispit.povecajBrojPrijavljenih();
        ispitRepository.flush();

        return PrijavaDTO.from(upisiPrijavu(student, ispit, provera));
    }

    // Kratka nasumična pauza koja raste sa brojem pokušaja (isto kao u Delu A).
    private static void pauza(int pokusaj) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(1, 5L + 5L * (pokusaj + 1)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
