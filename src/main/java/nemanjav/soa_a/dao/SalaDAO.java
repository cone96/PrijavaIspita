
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

    // Ukupan kapacitet ispita = zbir kapaciteta svih sala dodeljenih ispitu.
    public int getUkupanKapacitet(Connection con, int ispitId)
            throws SQLException {

        String sql = "SELECT COALESCE(SUM(s.kapacitet), 0) "
                   + "FROM ispit_sala x "
                   + "JOIN sala s ON s.id = x.sala_id "
                   + "WHERE x.ispit_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    // Sale dodeljene ispitu, sortirane po id-ju.
    public List<Sala> getByIspit(Connection con, int ispitId)
            throws SQLException {

        String sql = "SELECT s.* FROM sala s "
                   + "JOIN ispit_sala x ON x.sala_id = s.id "
                   + "WHERE x.ispit_id = ? ORDER BY s.id";

        List<Sala> sale = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Sala sala = new Sala();

                    sala.setId(rs.getInt("id"));
                    sala.setOznaka(rs.getString("oznaka"));
                    sala.setKapacitet(rs.getInt("kapacitet"));

                    sale.add(sala);
                }
            }
        }

        return sale;
    }

    // Prva sala ispita (po id-ju) u kojoj ima slobodnog mesta, ili null.
    // Poziva se dok je ispit zaključan (FOR UPDATE), pa je brojanje bezbedno.
    public Integer nadjiSlobodnuSalu(Connection con, int ispitId)
            throws SQLException {

        String sql = "SELECT s.id FROM ispit_sala x "
                   + "JOIN sala s ON s.id = x.sala_id "
                   + "WHERE x.ispit_id = ? "
                   + "AND s.kapacitet > ("
                   + "    SELECT COUNT(*) FROM prijava p "
                   + "    WHERE p.ispit_id = x.ispit_id "
                   + "    AND p.sala_id = s.id "
                   + "    AND p.status_prijave = 'PRIJAVLJEN') "
                   + "ORDER BY s.id LIMIT 1";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return null;
    }
}
