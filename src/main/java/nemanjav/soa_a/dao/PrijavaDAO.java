
package nemanjav.soa_a.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import nemanjav.soa_a.data.Prijava;
import nemanjav.soa_a.data.PrijavljeniStudent;

public class PrijavaDAO {

    // Provera da li student već ima aktivnu prijavu za ispit.
    public boolean existsActive(Connection con, int studentId,
                                int ispitId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM prijava "
                   + "WHERE student_id = ? AND ispit_id = ? "
                   + "AND status_prijave = 'PRIJAVLJEN'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Brojanje aktivnih prijava studenta u jednom ispitnom roku.
    public int countByStudentAndRok(Connection con, int studentId,
                                    int ispitniRokId)
            throws SQLException {

        String sql = "SELECT COUNT(*) "
                   + "FROM prijava p "
                   + "JOIN ispit i ON p.ispit_id = i.id "
                   + "WHERE p.student_id = ? "
                   + "AND i.ispitni_rok_id = ? "
                   + "AND p.status_prijave = 'PRIJAVLJEN'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, ispitniRokId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }
    
        // Pronalazak i zaključavanje prijave.
    public Prijava getByIdForUpdate(Connection con, int id)
            throws SQLException {

        String sql = "SELECT * FROM prijava WHERE id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Prijava prijava = new Prijava();

                    prijava.setId(rs.getInt("id"));
                    prijava.setStudentId(rs.getInt("student_id"));
                    prijava.setIspitId(rs.getInt("ispit_id"));
                    prijava.setDatumPrijave(
                            rs.getTimestamp("datum_prijave").toLocalDateTime()
                    );
                    prijava.setNaknada(rs.getBigDecimal("naknada"));
                    prijava.setStatusPrijave(
                            rs.getString("status_prijave")
                    );

                    Timestamp datumOdjave =
                            rs.getTimestamp("datum_odjave");

                    prijava.setDatumOdjave(
                            datumOdjave != null
                                    ? datumOdjave.toLocalDateTime()
                                    : null
                    );

                    int salaId = rs.getInt("sala_id");
                    prijava.setSalaId(rs.wasNull() ? null : salaId);

                    return prijava;
                }
            }
        }

        return null;
    }
    
    // Pronalazak prijave po ID-u, bez zaključavanja reda.
    public Prijava getById(Connection con, int id) throws SQLException {
        String sql = "SELECT * FROM prijava WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Prijava prijava = new Prijava();

                    prijava.setId(rs.getInt("id"));
                    prijava.setStudentId(rs.getInt("student_id"));
                    prijava.setIspitId(rs.getInt("ispit_id"));
                    prijava.setDatumPrijave(
                        rs.getTimestamp("datum_prijave").toLocalDateTime()
                    );
                    prijava.setNaknada(rs.getBigDecimal("naknada"));
                    prijava.setStatusPrijave(rs.getString("status_prijave"));

                    Timestamp datumOdjave =
                        rs.getTimestamp("datum_odjave");

                    prijava.setDatumOdjave(
                        datumOdjave != null
                            ? datumOdjave.toLocalDateTime()
                            : null
                    );

                    int salaId = rs.getInt("sala_id");
                    prijava.setSalaId(rs.wasNull() ? null : salaId);

                    return prijava;
                }
            }
        }

        return null;
    }  

    // Upis nove prijave.
    public void insert(Connection con, Prijava prijava)
            throws SQLException {

        String sql = "INSERT INTO prijava "
                   + "(student_id, ispit_id, datum_prijave, "
                   + "naknada, status_prijave, datum_odjave, sala_id) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, prijava.getStudentId());
            ps.setInt(2, prijava.getIspitId());
            ps.setTimestamp(3,
                    Timestamp.valueOf(prijava.getDatumPrijave()));
            ps.setBigDecimal(4, prijava.getNaknada());
            ps.setString(5, prijava.getStatusPrijave());

            if (prijava.getDatumOdjave() == null) {
                ps.setNull(6, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(6,
                        Timestamp.valueOf(prijava.getDatumOdjave()));
            }

            if (prijava.getSalaId() == null) {
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(7, prijava.getSalaId());
            }

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    prijava.setId(rs.getInt(1));
                }
            }
        }
    }  

    // Promena statusa prijave i evidentiranje datuma odjave.
    public int updateStatus(Connection con, int prijavaId,
                            String status, java.time.LocalDateTime datumOdjave)
            throws SQLException {

        String sql = "UPDATE prijava "
                   + "SET status_prijave = ?, datum_odjave = ? "
                   + "WHERE id = ? AND status_prijave = 'PRIJAVLJEN'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setTimestamp(2, Timestamp.valueOf(datumOdjave));
            ps.setInt(3, prijavaId);

            return ps.executeUpdate();
        }
    }

    // Aktivne prijave ispita sa podacima o studentu i sali,
    // sortirane po prezimenu, imenu i id-ju studenta.
    public List<PrijavljeniStudent> getAktivniByIspit(Connection con,
                                                      int ispitId)
            throws SQLException {

        String sql = "SELECT p.id AS prijava_id, p.student_id, "
                   + "st.ime, st.prezime, st.br_ind, "
                   + "p.sala_id, sa.oznaka AS sala_oznaka, p.datum_prijave "
                   + "FROM prijava p "
                   + "JOIN student st ON st.id = p.student_id "
                   + "LEFT JOIN sala sa ON sa.id = p.sala_id "
                   + "WHERE p.ispit_id = ? AND p.status_prijave = 'PRIJAVLJEN' "
                   + "ORDER BY st.prezime, st.ime, st.id";

        List<PrijavljeniStudent> rezultat = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, ispitId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    PrijavljeniStudent pr = new PrijavljeniStudent();

                    pr.setPrijavaId(rs.getInt("prijava_id"));
                    pr.setStudentId(rs.getInt("student_id"));
                    pr.setIme(rs.getString("ime"));
                    pr.setPrezime(rs.getString("prezime"));
                    pr.setBrInd(rs.getString("br_ind"));

                    int salaId = rs.getInt("sala_id");
                    pr.setSalaId(rs.wasNull() ? null : salaId);
                    pr.setSalaOznaka(rs.getString("sala_oznaka"));

                    pr.setDatumPrijave(
                            rs.getTimestamp("datum_prijave").toLocalDateTime());

                    rezultat.add(pr);
                }
            }
        }

        return rezultat;
    }
}
