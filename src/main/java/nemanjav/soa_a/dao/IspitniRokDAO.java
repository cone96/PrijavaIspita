
package nemanjav.soa_a.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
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
                IspitniRok rok = new IspitniRok();

                rok.setId(rs.getInt("id"));
                rok.setNaziv(rs.getString("naziv"));
                rok.setDatumPocetka(
                        rs.getDate("datum_pocetka").toLocalDate()
                );
                rok.setDatumZavrsetka(
                        rs.getDate("datum_zavrsetka").toLocalDate()
                );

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
                    IspitniRok rok = new IspitniRok();

                    rok.setId(rs.getInt("id"));
                    rok.setNaziv(rs.getString("naziv"));
                    rok.setDatumPocetka(
                            rs.getDate("datum_pocetka").toLocalDate()
                    );
                    rok.setDatumZavrsetka(
                            rs.getDate("datum_zavrsetka").toLocalDate()
                    );

                    return rok;
                }
            }
        }

        return null;
    }
    
}
