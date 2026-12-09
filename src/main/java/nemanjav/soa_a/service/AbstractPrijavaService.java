package nemanjav.soa_a.service;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.LocalTime;
import nemanjav.soa_a.dao.IspitDAO;
import nemanjav.soa_a.dao.IspitniRokDAO;
import nemanjav.soa_a.dao.PrijavaDAO;
import nemanjav.soa_a.dao.ResourcesManager;
import nemanjav.soa_a.dao.SalaDAO;
import nemanjav.soa_a.dao.StudentDAO;
import nemanjav.soa_a.data.Ispit;
import nemanjav.soa_a.data.IspitniRok;
import nemanjav.soa_a.data.Prijava;
import nemanjav.soa_a.data.Student;

/**
 * Zajednički deo svih verzija servisa za prijavu. Tri verzije imaju ista
 * poslovna pravila (proveri) i isti upis prijave; razlikuju se samo po tome
 * kako štite ograničene resurse (stanje računa i broj mesta na ispitu):
 * bez zaštite, pesimistički (SELECT ... FOR UPDATE) i optimistički (version).
 *
 * Odjava je ista u svim režimima (pesimistička).
 */
public abstract class AbstractPrijavaService implements PrijavaService {

    protected static final BigDecimal NAKNADA = new BigDecimal("1300.00");
    protected static final int MAX_PRIJAVA_PO_ROKU = 6;
    protected static final int ROK_ZA_ODJAVU_DANA = 4;

    protected final PrijavaDAO prijavaDAO = new PrijavaDAO();
    protected final StudentDAO studentDAO = new StudentDAO();
    protected final IspitDAO ispitDAO = new IspitDAO();
    protected final IspitniRokDAO ispitniRokDAO = new IspitniRokDAO();
    protected final SalaDAO salaDAO = new SalaDAO();

    // Rezultat provere poslovnih pravila.
    protected record Provera(int kapacitet, int salaId, LocalDateTime sada) { }

    protected static WebApplicationException greska(String poruka,
                                                    Response.Status status) {
        return new WebApplicationException(poruka, status);
    }

    // Jedna poslovna operacija = jedna konekcija = jedna transakcija.
    @Override
    public Prijava prijaviIspit(int studentId, int ispitId)
            throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {

            PrijavaServiceFactory.primeniIzolaciju(con);
            con.setAutoCommit(false);

            try {
                Prijava prijava = prijaviUTransakciji(con, studentId, ispitId);

                con.commit();

                return prijava;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Ovo je jedino što se razlikuje između tri verzije.
    protected abstract Prijava prijaviUTransakciji(Connection con,
            int studentId, int ispitId) throws SQLException;

    // Poslovna pravila prijave (isti redosled provera u svim verzijama).
    protected Provera proveri(Connection con, Student student, Ispit ispit)
            throws SQLException {

        int studentId = student.getId();
        int ispitId = ispit.getId();

        // Provera ispitnog roka i perioda prijavljivanja.
        IspitniRok rok = ispitniRokDAO.getById(con, ispit.getIspitniRokId());

        if (rok == null) {
            throw greska("Ispitni rok ne postoji.", Response.Status.NOT_FOUND);
        }

        LocalDateTime pocetakPrijave =
                rok.getDatumPocetkaPrijave().atStartOfDay();

        LocalDateTime krajPrijave =
                rok.getDatumZavrsetkaPrijave().atTime(LocalTime.MAX);

        LocalDateTime sada = LocalDateTime.now();

        if (sada.isBefore(pocetakPrijave) || sada.isAfter(krajPrijave)) {
            throw greska(
                    "Prijava nije dozvoljena van predviđenog perioda prijavljivanja.",
                    Response.Status.CONFLICT);
        }

        // Da li je student već prijavio ovaj ispit.
        if (prijavaDAO.existsActive(con, studentId, ispitId)) {
            throw greska("Student je već prijavio ovaj ispit.",
                    Response.Status.CONFLICT);
        }

        // Najviše 6 prijava po studentu u jednom roku.
        int brojPrijava = prijavaDAO.countByStudentAndRok(
                con, studentId, ispit.getIspitniRokId());

        if (brojPrijava >= MAX_PRIJAVA_PO_ROKU) {
            throw greska(
                    "Student već ima maksimalnih 6 prijava u ovom roku.",
                    Response.Status.CONFLICT);
        }

        // Stanje računa.
        if (student.getStanjeRacuna().compareTo(NAKNADA) < 0) {
            throw greska("Student nema dovoljno sredstava na računu.",
                    Response.Status.CONFLICT);
        }

        // Kapacitet = zbir kapaciteta svih sala ispita.
        int kapacitet = salaDAO.getUkupanKapacitet(con, ispitId);

        if (kapacitet == 0) {
            throw greska("Ispitu nije dodeljena nijedna sala.",
                    Response.Status.CONFLICT);
        }

        if (ispit.getBrojPrijavljenih() >= kapacitet) {
            throw greska("Sva mesta za ovaj ispit su popunjena.",
                    Response.Status.CONFLICT);
        }

        // Dodela sale: prva sala ispita sa slobodnim mestom.
        Integer salaId = salaDAO.nadjiSlobodnuSalu(con, ispitId);

        if (salaId == null) {
            throw greska("Nema slobodnog mesta ni u jednoj sali ispita.",
                    Response.Status.CONFLICT);
        }

        return new Provera(kapacitet, salaId, sada);
    }

    protected Prijava upisiPrijavu(Connection con, int studentId, int ispitId,
                                   Provera provera) throws SQLException {

        Prijava prijava = new Prijava();
        prijava.setStudentId(studentId);
        prijava.setIspitId(ispitId);
        prijava.setDatumPrijave(provera.sada());
        prijava.setNaknada(NAKNADA);
        prijava.setStatusPrijave("PRIJAVLJEN");
        prijava.setDatumOdjave(null);
        prijava.setSalaId(provera.salaId());

        prijavaDAO.insert(con, prijava);

        return prijava;
    }

    // Odjava studenta sa ispita.
    public Prijava odjaviIspit(int prijavaId) throws SQLException {
        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                // 1. Pronalazimo prijavu bez zaključavanja.
                Prijava pocetnaPrijava =
                    prijavaDAO.getById(con, prijavaId);

                if (pocetnaPrijava == null) {
                    throw new WebApplicationException(
                        "Prijava ne postoji.",
                        Response.Status.NOT_FOUND
                    );
                }

                int studentId = pocetnaPrijava.getStudentId();
                int ispitId = pocetnaPrijava.getIspitId();

                // 2. Zaključavamo studenta.
                Student student =
                    studentDAO.getByIdForUpdate(con, studentId);

                if (student == null) {
                    throw new WebApplicationException(
                        "Student ne postoji.",
                        Response.Status.NOT_FOUND
                    );
                }

                // 3. Zaključavamo ispit.
                Ispit ispit =
                    ispitDAO.getByIdForUpdate(con, ispitId);

                if (ispit == null) {
                    throw new WebApplicationException(
                        "Ispit ne postoji.",
                        Response.Status.NOT_FOUND
                    );
                }

                // 4. Zaključavamo prijavu i ponovo proveravamo njeno stanje.
                Prijava prijava =
                    prijavaDAO.getByIdForUpdate(con, prijavaId);

                if (prijava == null) {
                    throw new WebApplicationException(
                        "Prijava ne postoji.",
                        Response.Status.NOT_FOUND
                    );
                }

                if (!"PRIJAVLJEN".equals(prijava.getStatusPrijave())) {
                    throw new WebApplicationException(
                        "Prijava nije aktivna.",
                        Response.Status.CONFLICT
                    );
                }

                // Provera da se podaci nisu promenili između dva čitanja.
                if (prijava.getStudentId() != studentId
                        || prijava.getIspitId() != ispitId) {
                    throw new WebApplicationException(
                        "Podaci o prijavi su promenjeni.",
                        Response.Status.CONFLICT
                    );
                }

                // 5. Odjava je dozvoljena najkasnije 4 dana pre ispita.
                LocalDateTime sada = LocalDateTime.now();

                if (sada.isAfter(ispit.getTermin().minusDays(ROK_ZA_ODJAVU_DANA))) {
                    throw new WebApplicationException(
                        "Rok za odjavu je istekao (" + ROK_ZA_ODJAVU_DANA
                            + " dana pre ispita).",
                        Response.Status.CONFLICT
                    );
                }

                // 6. Vraćamo studentu iznos koji je stvarno platio.
                int brojAzuriranihStudenata =
                    studentDAO.creditBalance(
                        con,
                        studentId,
                        prijava.getNaknada()
                    );

                if (brojAzuriranihStudenata != 1) {
                    throw new WebApplicationException(
                        "Nije moguće uvećati stanje računa studenta.",
                        Response.Status.CONFLICT
                    );
                }

                // 7. Smanjujemo broj prijavljenih na ispitu.
                int brojAzuriranihIspita =
                    ispitDAO.decrementBrojPrijavljenih(con, ispitId);

                if (brojAzuriranihIspita != 1) {
                    throw new WebApplicationException(
                        "Nije moguće ažurirati broj prijavljenih studenata.",
                        Response.Status.CONFLICT
                    );
                }

                // 8. Menjamo status prijave i beležimo vreme odjave.
                int brojAzuriranihPrijava =
                    prijavaDAO.updateStatus(
                        con,
                        prijavaId,
                        "ODJAVLJEN",
                        sada
                    );

                if (brojAzuriranihPrijava != 1) {
                    throw new WebApplicationException(
                        "Nije moguće odjaviti prijavu.",
                        Response.Status.CONFLICT
                    );
                }

                con.commit();

                prijava.setStatusPrijave("ODJAVLJEN");
                prijava.setDatumOdjave(sada);

                return prijava;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
