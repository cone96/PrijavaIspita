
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

public class PrijavaService {

    private static final BigDecimal NAKNADA = new BigDecimal("1300.00");
    private static final int MAX_PRIJAVA_PO_ROKU = 6;
    private static final int ROK_ZA_ODJAVU_DANA = 4;

    private final PrijavaDAO prijavaDAO = new PrijavaDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final IspitDAO ispitDAO = new IspitDAO();
    private final IspitniRokDAO ispitniRokDAO = new IspitniRokDAO();
    private final SalaDAO salaDAO = new SalaDAO();

    public Prijava prijaviIspit(int studentId, int ispitId)
            throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                // 1. Zaključavanje studenta.
                Student student = studentDAO.getByIdForUpdate(con, studentId);

                if (student == null) {
                    throw new WebApplicationException(
                            "Student ne postoji.",
                            Response.Status.NOT_FOUND
                    );
                }

                // 2. Zaključavanje ispita.
                Ispit ispit = ispitDAO.getByIdForUpdate(con, ispitId);

                if (ispit == null) {
                    throw new WebApplicationException(
                            "Ispit ne postoji.",
                            Response.Status.NOT_FOUND
                    );
                }

                // 3. Provera ispitnog roka.
                IspitniRok rok = ispitniRokDAO.getById(
                        con, ispit.getIspitniRokId());

                if (rok == null) {
                    throw new WebApplicationException(
                            "Ispitni rok ne postoji.",
                            Response.Status.NOT_FOUND
                    );
                }

                LocalDateTime pocetakPrijave =
                        rok.getDatumPocetkaPrijave().atStartOfDay();

                LocalDateTime krajPrijave =
                        rok.getDatumZavrsetkaPrijave().atTime(LocalTime.MAX);

                LocalDateTime sada = LocalDateTime.now();

                if (sada.isBefore(pocetakPrijave)
                        || sada.isAfter(krajPrijave)) {
                    throw new WebApplicationException(
                            "Prijava nije dozvoljena van predviđenog perioda prijavljivanja.",
                            Response.Status.CONFLICT
                    );
                }

                // 4. Provera da li je student već prijavio ovaj ispit.
                if (prijavaDAO.existsActive(con, studentId, ispitId)) {
                    throw new WebApplicationException(
                            "Student je već prijavio ovaj ispit.",
                            Response.Status.CONFLICT
                    );
                }

                // 5. Provera maksimalnog broja prijava u roku.
                int brojPrijava = prijavaDAO.countByStudentAndRok(
                        con, studentId, ispit.getIspitniRokId());

                if (brojPrijava >= MAX_PRIJAVA_PO_ROKU) {
                    throw new WebApplicationException(
                            "Student već ima maksimalnih 6 prijava u ovom roku.",
                            Response.Status.CONFLICT
                    );
                }

                // 6. Provera stanja računa.
                if (student.getStanjeRacuna().compareTo(NAKNADA) < 0) {
                    throw new WebApplicationException(
                            "Student nema dovoljno sredstava na računu.",
                            Response.Status.CONFLICT
                    );
                }

                // 7. Provera kapaciteta (zbir kapaciteta svih sala ispita).
                int kapacitet = salaDAO.getUkupanKapacitet(con, ispitId);

                if (kapacitet == 0) {
                    throw new WebApplicationException(
                            "Ispitu nije dodeljena nijedna sala.",
                            Response.Status.CONFLICT
                    );
                }

                if (ispit.getBrojPrijavljenih() >= kapacitet) {
                    throw new WebApplicationException(
                            "Sva mesta za ovaj ispit su popunjena.",
                            Response.Status.CONFLICT
                    );
                }

                // 7b. Dodela sale: prva sala ispita sa slobodnim mestom.
                Integer salaId = salaDAO.nadjiSlobodnuSalu(con, ispitId);

                if (salaId == null) {
                    throw new WebApplicationException(
                            "Nema slobodnog mesta ni u jednoj sali ispita.",
                            Response.Status.CONFLICT
                    );
                }

                // 8. Zaduženje studentskog računa.
                int zaduzenje = studentDAO.debitBalance(
                        con, studentId, NAKNADA);

                if (zaduzenje != 1) {
                    throw new WebApplicationException(
                            "Nije moguće zadužiti studentski račun.",
                            Response.Status.CONFLICT
                    );
                }

                // 9. Povećanje broja prijavljenih.
                int povecanje = ispitDAO.incrementBrojPrijavljenih(
                        con, ispitId, kapacitet);

                if (povecanje != 1) {
                    throw new WebApplicationException(
                            "Nema više slobodnih mesta za ovaj ispit.",
                            Response.Status.CONFLICT
                    );
                }

                // 10. Kreiranje prijave.
                Prijava prijava = new Prijava();
                prijava.setStudentId(studentId);
                prijava.setIspitId(ispitId);
                prijava.setDatumPrijave(sada);
                prijava.setNaknada(NAKNADA);
                prijava.setStatusPrijave("PRIJAVLJEN");
                prijava.setDatumOdjave(null);
                prijava.setSalaId(salaId);

                prijavaDAO.insert(con, prijava);

                // 11. Potvrda transakcije.
                con.commit();

                return prijava;

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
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
