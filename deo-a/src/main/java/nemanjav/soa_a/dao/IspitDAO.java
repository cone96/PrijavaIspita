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

    // Mapiranje jednog reda tabele ispit (bez sala, one se učitavaju posebno).
    private Ispit mapIspit(ResultSet rs) throws SQLException {
        Ispit ispit = new Ispit();

        ispit.setId(rs.getInt("id"));
        ispit.setNaziv(rs.getString("naziv"));
        ispit.setTermin(rs.getTimestamp("termin").toLocalDateTime());
        ispit.setIspitniRokId(rs.getInt("ispitni_rok_id"));
        ispit.setNastavnik(rs.getString("nastavnik"));
        ispit.setBrojPrijavljenih(rs.getInt("broj_prijavljenih"));
        ispit.setVersion(rs.getLong("version"));

        return ispit;
    }

    // Učitavanje sala ispita iz tabele ispit_sala.
    private void ucitajSale(Connection con, Ispit ispit) throws SQLException {
        String sql = "SELECT sala_id FROM ispit_sala "
                   + "WHERE ispit_id = ? ORDER BY sala_id";

        List<Integer> sale = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ispit.getId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sale.add(rs.getInt(1));
                }
            }
        }

        ispit.setSaleIds(sale);
    }

    // Upis sala ispita u tabelu ispit_sala.
    private void upisiSale(Connection con, Ispit ispit) throws SQLException {
        String sql = "INSERT INTO ispit_sala (ispit_id, sala_id) VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Integer salaId : ispit.getSaleIds()) {
                ps.setInt(1, ispit.getId());
                ps.setInt(2, salaId);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void obrisiSale(Connection con, int ispitId) throws SQLException {
        String sql = "DELETE FROM ispit_sala WHERE ispit_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ispitId);
            ps.executeUpdate();
        }
    }

    public Ispit getById(Connection con, int id) throws SQLException {
        String sql = "SELECT * FROM ispit WHERE id = ?";

        Ispit ispit = null;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ispit = mapIspit(rs);
                }
            }
        }

        if (ispit != null) {
            ucitajSale(con, ispit);
        }

        return ispit;
    }

    // Jedna stranica ispita, opciono filtrirana po ispitnom roku
    // (ispitniRokId == null znači bez filtera), sortirana po id-ju.
    public List<Ispit> getPage(Connection con, Integer ispitniRokId,
                               int limit, int offset) throws SQLException {

        String sql = "SELECT * FROM ispit "
                   + (ispitniRokId != null ? "WHERE ispitni_rok_id = ? " : "")
                   + "ORDER BY id LIMIT ? OFFSET ?";

        List<Ispit> ispiti = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;

            if (ispitniRokId != null) {
                ps.setInt(i++, ispitniRokId);
            }

            ps.setInt(i++, limit);
            ps.setInt(i, offset);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ispiti.add(mapIspit(rs));
                }
            }
        }

        for (Ispit ispit : ispiti) {
            ucitajSale(con, ispit);
        }

        return ispiti;
    }

    public long count(Connection con, Integer ispitniRokId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM ispit "
                   + (ispitniRokId != null ? "WHERE ispitni_rok_id = ?" : "");

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            if (ispitniRokId != null) {
                ps.setInt(1, ispitniRokId);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    public Ispit getByIdForUpdate(Connection con, int id) throws SQLException {
        String sql = "SELECT * FROM ispit WHERE id = ? FOR UPDATE";

        Ispit ispit = null;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ispit = mapIspit(rs);
                }
            }
        }

        if (ispit != null) {
            ucitajSale(con, ispit);
        }

        return ispit;
    }

    public void insert(Connection con, Ispit ispit) throws SQLException {
        String sql = "INSERT INTO ispit "
                   + "(naziv, termin, ispitni_rok_id, nastavnik, "
                   + "broj_prijavljenih) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, ispit.getNaziv());
            ps.setTimestamp(2, Timestamp.valueOf(ispit.getTermin()));
            ps.setInt(3, ispit.getIspitniRokId());
            ps.setString(4, ispit.getNastavnik());
            ps.setInt(5, ispit.getBrojPrijavljenih());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    ispit.setId(rs.getInt(1));
                }
            }
        }

        upisiSale(con, ispit);
    }

    public int update(Connection con, Ispit ispit) throws SQLException {
        String sql = "UPDATE ispit "
                   + "SET naziv = ?, termin = ?, ispitni_rok_id = ?, "
                   + "nastavnik = ?, version = version + 1 "
                   + "WHERE id = ?";

        int izmenjeno;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, ispit.getNaziv());
            ps.setTimestamp(2, Timestamp.valueOf(ispit.getTermin()));
            ps.setInt(3, ispit.getIspitniRokId());
            ps.setString(4, ispit.getNastavnik());
            ps.setInt(5, ispit.getId());

            izmenjeno = ps.executeUpdate();
        }

        if (izmenjeno > 0) {
            obrisiSale(con, ispit.getId());
            upisiSale(con, ispit);
        }

        return izmenjeno;
    }

    public int incrementBrojPrijavljenih(Connection con, int ispitId,
                                         int kapacitet) throws SQLException {
        String sql = "UPDATE ispit "
                   + "SET broj_prijavljenih = broj_prijavljenih + 1, "
                   + "version = version + 1 "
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
                   + "SET broj_prijavljenih = broj_prijavljenih - 1, "
                   + "version = version + 1 "
                   + "WHERE id = ? AND broj_prijavljenih > 0";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ispitId);
            return ps.executeUpdate();
        }
    }

    public int delete(Connection con, int id) throws SQLException {
        // Prvo se brišu veze sa salama, jer ispit_sala referencira ispit.
        obrisiSale(con, id);

        String sql = "DELETE FROM ispit WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    // Samo za verziju bez zaštite: upis vrednosti izračunate u Javi iz ranije
    // pročitanog brojača (read-modify-write, podložno lost update-u).
    public int setBrojPrijavljenih(Connection con, int ispitId, int vrednost)
            throws SQLException {

        String sql = "UPDATE ispit "
                   + "SET broj_prijavljenih = ?, version = version + 1 "
                   + "WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, vrednost);
            ps.setInt(2, ispitId);
            return ps.executeUpdate();
        }
    }

    // Optimističko zaključavanje: uvećanje uspeva samo ako se verzija reda
    // nije promenila od čitanja. Vraća 0 kada je neko drugi već menjao red.
    public int incrementBrojPrijavljenihVersioned(Connection con, int ispitId,
                                                  long ocekivanaVerzija)
            throws SQLException {

        String sql = "UPDATE ispit "
                   + "SET broj_prijavljenih = broj_prijavljenih + 1, "
                   + "version = version + 1 "
                   + "WHERE id = ? AND version = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ispitId);
            ps.setLong(2, ocekivanaVerzija);
            return ps.executeUpdate();
        }
    }
}
