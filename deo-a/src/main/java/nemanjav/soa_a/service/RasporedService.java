package nemanjav.soa_a.service;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import nemanjav.soa_a.dao.IspitDAO;
import nemanjav.soa_a.dao.PrijavaDAO;
import nemanjav.soa_a.dao.ResourcesManager;
import nemanjav.soa_a.dao.SalaDAO;
import nemanjav.soa_a.data.Ispit;
import nemanjav.soa_a.data.PrijavljeniStudent;
import nemanjav.soa_a.data.Sala;
import nemanjav.soa_a.dto.ListaPrijavljenihDTO;
import nemanjav.soa_a.dto.PrijavljeniStudentDTO;
import nemanjav.soa_a.dto.RasporedDTO;
import nemanjav.soa_a.dto.SalaRasporedDTO;

// Izveštaji nad prijavama ispita (samo čitanje).
public class RasporedService {

    private static final DateTimeFormatter ISO =
            DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final IspitDAO ispitDAO = new IspitDAO();
    private final PrijavaDAO prijavaDAO = new PrijavaDAO();
    private final SalaDAO salaDAO = new SalaDAO();

    // Raspored prijavljenih po salama.
    public RasporedDTO getRaspored(int ispitId) throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                Ispit ispit = nadjiIspit(con, ispitId);

                List<Sala> sale = salaDAO.getByIspit(con, ispitId);
                List<PrijavljeniStudent> prijavljeni =
                        prijavaDAO.getAktivniByIspit(con, ispitId);

                List<SalaRasporedDTO> saleDto = new ArrayList<>();
                int ukupanKapacitet = 0;

                for (Sala sala : sale) {
                    List<PrijavljeniStudentDTO> studenti = new ArrayList<>();

                    for (PrijavljeniStudent p : prijavljeni) {
                        if (Objects.equals(p.getSalaId(), sala.getId())) {
                            studenti.add(toDTO(p));
                        }
                    }

                    saleDto.add(new SalaRasporedDTO(
                            sala.getId(),
                            sala.getOznaka(),
                            sala.getKapacitet(),
                            studenti.size(),
                            studenti));

                    ukupanKapacitet += sala.getKapacitet();
                }

                con.commit();

                return new RasporedDTO(
                        ispit.getId(),
                        ispit.getNaziv(),
                        ispit.getTermin().format(ISO),
                        ispit.getNastavnik(),
                        ukupanKapacitet,
                        prijavljeni.size(),
                        saleDto);

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Lista prijavljenih za nastavnika (sortirana po prezimenu).
    public ListaPrijavljenihDTO getPrijavljeni(int ispitId)
            throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                Ispit ispit = nadjiIspit(con, ispitId);

                List<PrijavljeniStudentDTO> studenti = new ArrayList<>();

                for (PrijavljeniStudent p
                        : prijavaDAO.getAktivniByIspit(con, ispitId)) {
                    studenti.add(toDTO(p));
                }

                con.commit();

                return new ListaPrijavljenihDTO(
                        ispit.getId(),
                        ispit.getNaziv(),
                        ispit.getTermin().format(ISO),
                        ispit.getNastavnik(),
                        studenti.size(),
                        studenti);

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private Ispit nadjiIspit(Connection con, int ispitId) throws SQLException {
        Ispit ispit = ispitDAO.getById(con, ispitId);

        if (ispit == null) {
            throw new WebApplicationException(
                    "Ispit ne postoji.",
                    Response.Status.NOT_FOUND
            );
        }

        return ispit;
    }

    private PrijavljeniStudentDTO toDTO(PrijavljeniStudent p) {
        return new PrijavljeniStudentDTO(
                p.getPrijavaId(),
                p.getStudentId(),
                p.getIme(),
                p.getPrezime(),
                p.getBrInd(),
                p.getSalaId(),
                p.getSalaOznaka(),
                p.getDatumPrijave().format(ISO));
    }
}
