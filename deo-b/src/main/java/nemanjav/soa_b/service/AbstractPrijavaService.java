package nemanjav.soa_b.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import nemanjav.soa_b.dto.PrijavaDTO;
import nemanjav.soa_b.entity.Ispit;
import nemanjav.soa_b.entity.IspitniRok;
import nemanjav.soa_b.entity.Prijava;
import nemanjav.soa_b.entity.Sala;
import nemanjav.soa_b.entity.StatusPrijave;
import nemanjav.soa_b.entity.Student;
import nemanjav.soa_b.exception.ConflictException;
import nemanjav.soa_b.exception.NotFoundException;
import nemanjav.soa_b.repository.IspitRepository;
import nemanjav.soa_b.repository.PrijavaRepository;
import nemanjav.soa_b.repository.SalaRepository;
import nemanjav.soa_b.repository.StudentRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Zajednički deo svih verzija prijave: poslovna pravila (isti redosled
 * provera kao u Delu A), upis prijave i odjava. Podklase određuju samo
 * kako se student i ispit učitavaju i menjaju pri prijavi.
 */
public abstract class AbstractPrijavaService implements PrijavaService {

    // Parametri za c = 8.
    protected static final BigDecimal NAKNADA = new BigDecimal("1300.00");
    protected static final int MAX_PRIJAVA_PO_ROKU = 6;
    protected static final int ROK_ZA_ODJAVU_DANA = 4;

    protected final StudentRepository studentRepository;
    protected final IspitRepository ispitRepository;
    protected final PrijavaRepository prijavaRepository;
    protected final SalaRepository salaRepository;

    protected AbstractPrijavaService(StudentRepository studentRepository,
                                     IspitRepository ispitRepository,
                                     PrijavaRepository prijavaRepository,
                                     SalaRepository salaRepository) {
        this.studentRepository = studentRepository;
        this.ispitRepository = ispitRepository;
        this.prijavaRepository = prijavaRepository;
        this.salaRepository = salaRepository;
    }

    // Rezultat provere: dodeljena sala i trenutak prijave.
    protected record Provera(Sala sala, LocalDateTime sada) {
    }

    // Poslovna pravila prijave. Baca 409 kod prvog prekršenog pravila.
    protected Provera proveri(Student student, Ispit ispit) {
        int studentId = student.getId();
        int ispitId = ispit.getId();
        LocalDateTime sada = sada();

        // Period prijavljivanja (obe granice uključivo, ceo dan).
        IspitniRok rok = ispit.getIspitniRok();
        if (!rok.prijavaOtvorena(sada.toLocalDate())) {
            throw new ConflictException(
                    "Prijava nije dozvoljena van predviđenog perioda prijavljivanja.");
        }

        if (prijavaRepository.postojiAktivna(studentId, ispitId)) {
            throw new ConflictException("Student je već prijavio ovaj ispit.");
        }

        if (prijavaRepository.brojAktivnihURoku(studentId, rok.getId()) >= MAX_PRIJAVA_PO_ROKU) {
            throw new ConflictException("Student već ima maksimalnih 6 prijava u ovom roku.");
        }

        if (student.getStanjeRacuna().compareTo(NAKNADA) < 0) {
            throw new ConflictException("Student nema dovoljno sredstava na računu.");
        }

        long kapacitet = salaRepository.ukupanKapacitet(ispitId);
        if (kapacitet == 0) {
            throw new ConflictException("Ispitu nije dodeljena nijedna sala.");
        }
        if (ispit.getBrojPrijavljenih() >= kapacitet) {
            throw new ConflictException("Sva mesta za ovaj ispit su popunjena.");
        }

        // Prva sala ispita (po id-ju) u kojoj ima slobodnog mesta.
        List<Sala> slobodne = salaRepository.slobodneSale(ispitId);
        if (slobodne.isEmpty()) {
            throw new ConflictException("Nema slobodnog mesta ni u jednoj sali ispita.");
        }

        return new Provera(slobodne.get(0), sada);
    }

    protected Prijava upisiPrijavu(Student student, Ispit ispit, Provera provera) {
        // IDENTITY: INSERT se izvršava odmah i prijava dobija id.
        return prijavaRepository.save(
                new Prijava(student, ispit, provera.sala(), NAKNADA, provera.sada()));
    }

    // Odjava je ista u svim verzijama: zaključava studenta, ispit i prijavu
    // (tim redosledom), vraća stvarno plaćenu naknadu i smanjuje brojač.
    // Ostali studenti se ne premeštaju iz svojih sala.
    @Override
    @Transactional
    public PrijavaDTO odjaviIspit(int prijavaId) {
        PrijavaRepository.Kljucevi kljucevi = prijavaRepository.findKljuceviById(prijavaId)
                .orElseThrow(() -> new NotFoundException("Prijava ne postoji."));

        Student student = studentRepository.findByIdForUpdate(kljucevi.getStudentId())
                .orElseThrow(() -> new NotFoundException("Student ne postoji."));

        Ispit ispit = ispitRepository.findByIdForUpdate(kljucevi.getIspitId())
                .orElseThrow(() -> new NotFoundException("Ispit ne postoji."));

        Prijava prijava = prijavaRepository.findByIdForUpdate(prijavaId)
                .orElseThrow(() -> new NotFoundException("Prijava ne postoji."));

        if (prijava.getStatusPrijave() != StatusPrijave.PRIJAVLJEN) {
            throw new ConflictException("Prijava nije aktivna.");
        }

        // Rok za odjavu: najkasnije 4 dana pre termina ispita (uključivo).
        LocalDateTime sada = sada();
        if (sada.isAfter(ispit.getTermin().minusDays(ROK_ZA_ODJAVU_DANA))) {
            throw new ConflictException(
                    "Rok za odjavu je istekao (" + ROK_ZA_ODJAVU_DANA + " dana pre ispita).");
        }

        // Nema eksplicitnih UPDATE-ova: Hibernate pri commit-u upisuje sve
        // izmenjene entitete (dirty checking).
        student.uplati(prijava.getNaknada());
        ispit.smanjiBrojPrijavljenih();
        prijava.odjavi(sada);

        return PrijavaDTO.from(prijava);
    }

    // Kolone su DATETIME bez delova sekunde, pa se i u Javi radi u sekundama.
    protected static LocalDateTime sada() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }
}
