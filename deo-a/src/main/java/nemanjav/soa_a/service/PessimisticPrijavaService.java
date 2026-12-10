package nemanjav.soa_a.service;

import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.SQLException;
import nemanjav.soa_a.data.Ispit;
import nemanjav.soa_a.data.Prijava;
import nemanjav.soa_a.data.Student;

/**
 * Pesimističko zaključavanje: student i ispit se čitaju sa SELECT ... FOR
 * UPDATE (uvek istim redosledom: student, pa ispit, da ne bi došlo do
 * deadlock-a), a zaduženje i uvećanje brojača su uz to uslovni UPDATE-ovi.
 */
public class PessimisticPrijavaService extends AbstractPrijavaService {

    @Override
    protected Prijava prijaviUTransakciji(Connection con, int studentId,
            int ispitId) throws SQLException {

        Student student = studentDAO.getByIdForUpdate(con, studentId);

        if (student == null) {
            throw greska("Student ne postoji.", Response.Status.NOT_FOUND);
        }

        Ispit ispit = ispitDAO.getByIdForUpdate(con, ispitId);

        if (ispit == null) {
            throw greska("Ispit ne postoji.", Response.Status.NOT_FOUND);
        }

        Provera provera = proveri(con, student, ispit);

        if (studentDAO.debitBalance(con, studentId, NAKNADA) != 1) {
            throw greska("Nije moguće zadužiti studentski račun.",
                    Response.Status.CONFLICT);
        }

        if (ispitDAO.incrementBrojPrijavljenih(
                con, ispitId, provera.kapacitet()) != 1) {
            throw greska("Nema više slobodnih mesta za ovaj ispit.",
                    Response.Status.CONFLICT);
        }

        return upisiPrijavu(con, studentId, ispitId, provera);
    }
}
