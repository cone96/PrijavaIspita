package nemanjav.soa_a.service;

import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.SQLException;
import nemanjav.soa_a.data.Ispit;
import nemanjav.soa_a.data.Prijava;
import nemanjav.soa_a.data.Student;

/**
 * Verzija BEZ ZAŠTITE, namerno neispravna: čita, proverava u Javi, pa upisuje
 * vrednosti izračunate iz pročitanog stanja (read-modify-write). Nema
 * zaključavanja ni uslovnih UPDATE-ova, pa pod istovremenim zahtevima nastaje
 * prekoračen kapacitet, izgubljena izmena brojača i pogrešno stanje računa.
 * Služi samo da test konkurentnosti pokaže grešku.
 */
public class NoLockPrijavaService extends AbstractPrijavaService {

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

        // Nova vrednost se računa iz podatka koji je u međuvremenu mogao
        // da postane zastareo.
        studentDAO.setStanjeRacuna(con, studentId,
                student.getStanjeRacuna().subtract(NAKNADA));

        ispitDAO.setBrojPrijavljenih(con, ispitId,
                ispit.getBrojPrijavljenih() + 1);

        return upisiPrijavu(con, studentId, ispitId, provera);
    }
}
