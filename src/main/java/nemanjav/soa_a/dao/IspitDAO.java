
package nemanjav.soa_a.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import nemanjav.soa_a.data.Ispit;

public class IspitDAO {

    public List<Ispit> getAll(Connection con) throws SQLException {

        String sql = "SELECT * FROM ispit";

        List<Ispit> ispiti = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Ispit ispit = new Ispit();

                ispit.setId(rs.getInt("id"));
                ispit.setNaziv(rs.getString("naziv"));
                ispit.setTermin(rs.getTimestamp("termin").toLocalDateTime());
                ispit.setIspitniRokId(rs.getInt("ispitni_rok_id"));
                ispit.setSalaId(rs.getInt("sala_id"));
                ispit.setBrojPrijavljenih(rs.getInt("broj_prijavljenih"));

                ispiti.add(ispit);
            }
        }

        return ispiti;
    }

    public Ispit getById(Connection con, int id) throws SQLException {

        String sql = "SELECT * FROM ispit WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Ispit ispit = new Ispit();

                    ispit.setId(rs.getInt("id"));
                    ispit.setNaziv(rs.getString("naziv"));
                    ispit.setTermin(rs.getTimestamp("termin").toLocalDateTime());
                    ispit.setIspitniRokId(rs.getInt("ispitni_rok_id"));
                    ispit.setSalaId(rs.getInt("sala_id"));
                    ispit.setBrojPrijavljenih(rs.getInt("broj_prijavljenih"));

                    return ispit;
                }
            }
        }

        return null;
    }
    
    
    public List<Ispit> getByIspitniRok(Connection con, int ispitniRokId)
            throws SQLException {

        String sql = "SELECT * FROM ispit WHERE ispitni_rok_id = ?";

        List<Ispit> ispiti = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ispitniRokId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Ispit ispit = new Ispit();

                    ispit.setId(rs.getInt("id"));
                    ispit.setNaziv(rs.getString("naziv"));
                    ispit.setTermin(rs.getTimestamp("termin").toLocalDateTime());
                    ispit.setIspitniRokId(rs.getInt("ispitni_rok_id"));
                    ispit.setSalaId(rs.getInt("sala_id"));
                    ispit.setBrojPrijavljenih(rs.getInt("broj_prijavljenih"));

                    ispiti.add(ispit);
                }
            }
        }

        return ispiti;
    }
    
    public Ispit getByIdForUpdate(Connection con, int id) throws SQLException {

        String sql = "SELECT * FROM ispit WHERE id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Ispit ispit = new Ispit();
                    ispit.setId(rs.getInt("id"));
                    ispit.setNaziv(rs.getString("naziv"));
                    ispit.setTermin(rs.getTimestamp("termin").toLocalDateTime());
                    ispit.setIspitniRokId(rs.getInt("ispitni_rok_id"));
                    ispit.setSalaId(rs.getInt("sala_id"));
                    ispit.setBrojPrijavljenih(rs.getInt("broj_prijavljenih"));

                    return ispit;
                }
            }
        }

        return null;
    }


    public void insert(Connection con, Ispit ispit) throws SQLException {

        String sql = "INSERT INTO ispit "
                   + "(naziv, termin, ispitni_rok_id, sala_id, broj_prijavljenih) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, ispit.getNaziv());
            ps.setTimestamp(2, Timestamp.valueOf(ispit.getTermin()));
            ps.setInt(3, ispit.getIspitniRokId());
            ps.setInt(4, ispit.getSalaId());
            ps.setInt(5, ispit.getBrojPrijavljenih());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    ispit.setId(rs.getInt(1));
                }
            }
        }
    }

    public int update(Connection con, Ispit ispit) throws SQLException {

        String sql = "UPDATE ispit "
                   + "SET naziv = ?, termin = ?, ispitni_rok_id = ?, "
                   + "sala_id = ? "
                   + "WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, ispit.getNaziv());
            ps.setTimestamp(2, Timestamp.valueOf(ispit.getTermin()));
            ps.setInt(3, ispit.getIspitniRokId());
            ps.setInt(4, ispit.getSalaId());
            ps.setInt(5, ispit.getId());

            return ps.executeUpdate();
        }
    }
    
    public int incrementBrojPrijavljenih(Connection con, int ispitId,
                                     int kapacitet) throws SQLException {

        String sql = "UPDATE ispit "
                   + "SET broj_prijavljenih = broj_prijavljenih + 1 "
                   + "WHERE id = ? AND broj_prijavljenih < ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ispitId);
            ps.setInt(2, kapacitet);

            return ps.executeUpdate();
        }
    }
    
    public int decrementBrojPrijavljenih(Connection con, int ispitId)
            throws SQLException {

        String sql = "UPDATE ispit "
                   + "SET broj_prijavljenih = broj_prijavljenih - 1 "
                   + "WHERE id = ? AND broj_prijavljenih > 0";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ispitId);

            return ps.executeUpdate();
        }
    }

    public int delete(Connection con, int id) throws SQLException {

        String sql = "DELETE FROM ispit WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate();
        }
    }
}
