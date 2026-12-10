
package nemanjav.soa_a.service;

import java.sql.Connection;
import java.sql.SQLException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;
import nemanjav.soa_a.dao.IspitDAO;
import nemanjav.soa_a.dao.ResourcesManager;
import nemanjav.soa_a.data.Ispit;

public class IspitService {

    private final IspitDAO ispitDAO = new IspitDAO();

    public List<Ispit> getAll() throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                List<Ispit> ispiti = ispitDAO.getAll(con);
                con.commit();
                return ispiti;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public Ispit getById(int id) throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                Ispit ispit = ispitDAO.getById(con, id);
                con.commit();
                return ispit;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
    
    public List<Ispit> getByIspitniRok(int ispitniRokId)
            throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                List<Ispit> ispiti = ispitDAO.getByIspitniRok(con, ispitniRokId);

                con.commit();
                return ispiti;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }


    private void proveriSale(Ispit ispit) {
        if (ispit.getSaleIds() == null || ispit.getSaleIds().isEmpty()) {
            throw new WebApplicationException(
                    "Ispit mora imati bar jednu salu.",
                    Response.Status.BAD_REQUEST
            );
        }
    }

    public void insert(Ispit ispit) throws SQLException {
        proveriSale(ispit);

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                ispit.setBrojPrijavljenih(0);

                ispitDAO.insert(con, ispit);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean update(Ispit ispit) throws SQLException {
        proveriSale(ispit);

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                int brojIzmenjenih = ispitDAO.update(con, ispit);
                con.commit();

                return brojIzmenjenih > 0;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public boolean delete(int id) throws SQLException {

        try (Connection con = ResourcesManager.getConnection()) {
            con.setAutoCommit(false);

            try {
                int brojObrisanih = ispitDAO.delete(con, id);
                con.commit();

                return brojObrisanih > 0;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
