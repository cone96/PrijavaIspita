
package nemanjav.soa_a.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import nemanjav.soa_a.data.Sala;


public class SalaDAO {
    public List<Sala> getAll(Connection con) throws SQLException {

        String sql = "SELECT * FROM sala";

        List<Sala> sale = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Sala sala = new Sala();

                sala.setId(rs.getInt("id"));
                sala.setOznaka(rs.getString("oznaka"));
                sala.setKapacitet(rs.getInt("kapacitet"));

                sale.add(sala);
            }
        }

        return sale;
    }

    public Sala getById(Connection con, int id) throws SQLException {

        String sql = "SELECT * FROM sala WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Sala sala = new Sala();

                    sala.setId(rs.getInt("id"));
                    sala.setOznaka(rs.getString("oznaka"));
                    sala.setKapacitet(rs.getInt("kapacitet"));

                    return sala;
                }
            }
        }

        return null;
    }
}
