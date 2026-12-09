package nemanjav.soa_a.service;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ThreadLocalRandom;
import nemanjav.soa_a.data.Ispit;
import nemanjav.soa_a.data.Prijava;
import nemanjav.soa_a.data.Student;

/**
 * Optimističko zaključavanje (kolona version): čitanje bez zaključavanja,
 * a zaduženje i uvećanje brojača uspevaju samo ako se verzija reda nije
 * promenila (UPDATE ... WHERE id = ? AND version = ?). Ako je neko drugi
 * menjao red, nijedan red nije izmenjen, transakcija se poništava i
 * pokušaj se ponavlja (do ponovniPokusaji puta), pa 409.
 *
 * Svaki pokušaj je posebna transakcija na posebnoj konekciji.
 */
public class OptimisticPrijavaService extends AbstractPrijavaService {

    // Poruka sadrži reč "istovremenih" da ga klijent za opterećenje
    // prebroji odvojeno od poslovnih odbijanja.
    static class KonfliktVerzije extends WebApplicationException {
        KonfliktVerzije() {
            super("Konflikt istovremenih izmena (verzija), pokušajte ponovo.",
                    Response.Status.CONFLICT);
        }
    }

    private final int ponovniPokusaji;

    public OptimisticPrijavaService(int ponovniPokusaji) {
        this.ponovniPokusaji = Math.max(0, ponovniPokusaji);
    }

    @Override
    public Prijava prijaviIspit(int studentId, int ispitId)
            throws SQLException {

        for (int pokusaj = 0; ; pokusaj++) {
            try {
                return super.prijaviIspit(studentId, ispitId);

            } catch (KonfliktVerzije e) {
                if (pokusaj >= ponovniPokusaji) {
                    throw e;
                }
                pauza(pokusaj);
            }
        }
    }

    @Override
    protected Prijava prijaviUTransakciji(Connection con, int studentId,
            int ispitId) throws SQLException {

        Student student = studentDAO.getById(con, studentId);

        if (student == null) {
            throw greska("Student ne postoji.", Response.Status.NOT_FOUND);
        }

        Ispit ispit = ispitDAO.getById(con, ispitId);

        if (ispit == null) {
            throw greska("Ispit ne postoji.", Response.Status.NOT_FOUND);
        }

        Provera provera = proveri(con, student, ispit);

        if (studentDAO.debitBalanceVersioned(
                con, studentId, NAKNADA, student.getVersion()) != 1) {
            throw new KonfliktVerzije();
        }

        if (ispitDAO.incrementBrojPrijavljenihVersioned(
                con, ispitId, ispit.getVersion()) != 1) {
            throw new KonfliktVerzije();
        }

        return upisiPrijavu(con, studentId, ispitId, provera);
    }

    // Kratka nasumična pauza koja raste sa brojem pokušaja.
    private static void pauza(int pokusaj) {
        try {
            Thread.sleep(ThreadLocalRandom.current()
                    .nextLong(1, 5L + 5L * (pokusaj + 1)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
