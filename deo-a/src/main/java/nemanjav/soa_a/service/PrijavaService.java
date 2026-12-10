package nemanjav.soa_a.service;

import java.sql.SQLException;
import nemanjav.soa_a.data.Prijava;

public interface PrijavaService {

    Prijava prijaviIspit(int studentId, int ispitId) throws SQLException;

    Prijava odjaviIspit(int prijavaId) throws SQLException;
}
