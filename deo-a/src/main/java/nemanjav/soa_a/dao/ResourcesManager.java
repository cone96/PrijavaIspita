package nemanjav.soa_a.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Izvor konekcija: HikariCP pul podešen iz fajla db.properties.
 * Servisni sloj i dalje poziva getConnection() u try-with-resources;
 * close() konekcije je sada vraća u pul umesto da je zatvori.
 */
public class ResourcesManager {

    private static final HikariDataSource DATA_SOURCE = createDataSource();

    private ResourcesManager() {
    }

    private static HikariDataSource createDataSource() {

        Properties props = new Properties();

        try (InputStream in =
                ResourcesManager.class.getResourceAsStream("/db.properties")) {

            if (in == null) {
                throw new IllegalStateException(
                        "Fajl db.properties nije pronađen "
                                + "(src/main/resources).");
            }

            props.load(in);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Greška pri čitanju db.properties.", e);
        }

        String password = System.getenv("DB_PASSWORD");
        if (password == null) {
            password = props.getProperty("jdbc.password", "");
        }

        int poolSize = Integer.parseInt(props.getProperty("pool.size", "60"));

        HikariConfig config = new HikariConfig();
        config.setPoolName("prijava-ispita-pool");
        config.setJdbcUrl(jdbcUrl(props));
        config.setUsername(props.getProperty("jdbc.user"));
        config.setPassword(password);
        config.setMaximumPoolSize(poolSize);
        config.setMinimumIdle(Math.min(10, poolSize));
        config.setConnectionTimeout(Long.parseLong(
                props.getProperty("pool.connectionTimeoutMs", "30000")));

        return new HikariDataSource(config);
    }

    // Adresa baze: sistemsko svojstvo -Djdbc.url, pa promenljiva okruženja
    // JDBC_URL, pa db.properties. Tako isti LoadTestClient može da pripremi
    // podatke i u bazi Dela B (prijava_ispita_b) bez izmene fajla.
    private static String jdbcUrl(Properties props) {
        String url = System.getProperty("jdbc.url");

        if (url == null || url.isBlank()) {
            url = System.getenv("JDBC_URL");
        }

        return (url == null || url.isBlank())
                ? props.getProperty("jdbc.url")
                : url.trim();
    }

    // Poziva se pri pokretanju servera: pul se pravi odmah i aplikacija
    // odmah pada ako baza nije dostupna, a ne tek pri prvom zahtevu.
    public static void init() {
        // Pozivom ove metode učitava se klasa i pokreće createDataSource().
    }

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    public static void close() {
        DATA_SOURCE.close();
    }
}
