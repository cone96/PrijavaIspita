/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package nemanjav.soa_a.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import nemanjav.soa_a.data.Student;

/**
 *
 * @author nemvel
 */
public class StudentDAO {

    // Jedna stranica studenata, stabilno sortirana po id-ju.
    public List<Student> getPage(Connection con, int limit, int offset)
            throws SQLException {

        String sql = "SELECT * FROM student ORDER BY id LIMIT ? OFFSET ?";

        List<Student> studenti = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setInt(2, offset);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    Student student = new Student();

                    student.setId(rs.getInt("id"));
                    student.setIme(rs.getString("ime"));
                    student.setPrezime(rs.getString("prezime"));
                    student.setBrInd(rs.getString("br_ind"));
                    student.setStanjeRacuna(rs.getBigDecimal("stanje_racuna"));
                    student.setVersion(rs.getLong("version"));

                    studenti.add(student);
                }
            }
        }

        return studenti;
    }

    public long count(Connection con) throws SQLException {

        try (PreparedStatement ps =
                     con.prepareStatement("SELECT COUNT(*) FROM student");
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getLong(1) : 0;
        }
    }

    public Student getById(Connection con, int id) throws SQLException {

        String sql = "SELECT * FROM student WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Student student = new Student();

                    student.setId(rs.getInt("id"));
                    student.setIme(rs.getString("ime"));
                    student.setPrezime(rs.getString("prezime"));
                    student.setBrInd(rs.getString("br_ind"));
                    student.setStanjeRacuna(rs.getBigDecimal("stanje_racuna"));
                    student.setVersion(rs.getLong("version"));

                    return student;
                }
            }
        }

        return null;
    }
    
    
    public Student getByIdForUpdate(Connection con, int id)
            throws SQLException {

        String sql = "SELECT * FROM student WHERE id = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    Student student = new Student();

                    student.setId(rs.getInt("id"));
                    student.setIme(rs.getString("ime"));
                    student.setPrezime(rs.getString("prezime"));
                    student.setBrInd(rs.getString("br_ind"));
                    student.setStanjeRacuna(
                            rs.getBigDecimal("stanje_racuna")
                    );
                    student.setVersion(rs.getLong("version"));

                    return student;
                }
            }
        }

        return null;
    }


    public void insert(Connection con, Student student) throws SQLException {
        String sql = "INSERT INTO student "
                   + "(ime, prezime, br_ind, stanje_racuna) "
                   + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getIme());
            ps.setString(2, student.getPrezime());
            ps.setString(3, student.getBrInd());
            ps.setBigDecimal(4, student.getStanjeRacuna());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    student.setId(rs.getInt(1));
                }
            }
        }
    }
    
    public int update(Connection con, Student student) throws SQLException {
        String sql = "UPDATE student SET ime = ?, prezime = ?, "
                   + "br_ind = ?, stanje_racuna = ?, version = version + 1 "
                   + "WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, student.getIme());
            ps.setString(2, student.getPrezime());
            ps.setString(3, student.getBrInd());
            ps.setBigDecimal(4, student.getStanjeRacuna());
            ps.setInt(5, student.getId());

            return ps.executeUpdate();
        }
    }

    // Umanjenje stanja računa studenta.
    public int debitBalance(Connection con, int studentId,
                            java.math.BigDecimal amount)
            throws SQLException {

        String sql = "UPDATE student "
                   + "SET stanje_racuna = stanje_racuna - ?, "
                   + "version = version + 1 "
                   + "WHERE id = ? AND stanje_racuna >= ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, studentId);
            ps.setBigDecimal(3, amount);

            return ps.executeUpdate();
        }
    }
    
    // Uvećanje stanja računa studenta.
    public int creditBalance(Connection con, int studentId,
                             java.math.BigDecimal amount)
            throws SQLException {

        String sql = "UPDATE student "
                   + "SET stanje_racuna = stanje_racuna + ?, "
                   + "version = version + 1 "
                   + "WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, studentId);

            return ps.executeUpdate();
        }
    }

    public int delete(Connection con, int id) throws SQLException {

        String sql = "DELETE FROM student WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            return ps.executeUpdate();
        }
    }

    // Samo za verziju bez zaštite: upis vrednosti koja je izračunata u Javi
    // iz ranije pročitanog stanja (read-modify-write, podložno lost update-u).
    public int setStanjeRacuna(Connection con, int studentId,
                               java.math.BigDecimal novoStanje)
            throws SQLException {

        String sql = "UPDATE student "
                   + "SET stanje_racuna = ?, version = version + 1 "
                   + "WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, novoStanje);
            ps.setInt(2, studentId);

            return ps.executeUpdate();
        }
    }

    // Optimističko zaključavanje: zaduženje uspeva samo ako se verzija reda
    // nije promenila od čitanja. Vraća 0 kada je neko drugi već menjao red.
    public int debitBalanceVersioned(Connection con, int studentId,
                                     java.math.BigDecimal amount,
                                     long ocekivanaVerzija)
            throws SQLException {

        String sql = "UPDATE student "
                   + "SET stanje_racuna = stanje_racuna - ?, "
                   + "version = version + 1 "
                   + "WHERE id = ? AND version = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBigDecimal(1, amount);
            ps.setInt(2, studentId);
            ps.setLong(3, ocekivanaVerzija);

            return ps.executeUpdate();
        }
    }
}
