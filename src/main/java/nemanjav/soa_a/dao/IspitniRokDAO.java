
package nemanjav.soa_a.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import nemanjav.soa_a.data.IspitniRok;

public class IspitniRokDAO {

    public List<IspitniRok> getAll(Connection con) throws SQLException {

        String sql = "SELECT * FROM ispitni_rok";

        List<IspitniRok> rokovi = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                IspitniRok rok = mapResultSet(rs);
                rokovi.add(rok);
            }
        }

        return rokovi;
    }

    public IspitniRok getById(Connection con, int id) throws SQLException {

        String sql = "SELECT * FROM ispitni_rok WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }

        return null;
    }

    private IspitniRok mapResultSet(ResultSet rs) throws SQLException {

        IspitniRok rok = new IspitniRok();

        rok.setId(rs.getInt("id"));
        rok.setNaziv(rs.getString("naziv"));
        rok.setDatumPocetka(rs.getDate("datum_pocetka").toLocalDate());
        rok.setDatumZavrsetka(rs.getDate("datum_zavrsetka").toLocalDate());
        rok.setDatumPocetkaPrijave(
                rs.getDate("datum_pocetka_prijave").toLocalDate()
        );
        rok.setDatumZavrsetkaPrijave(
                rs.getDate("datum_zavrsetka_prijave").toLocalDate()
        );

        return rok;
    }
}
