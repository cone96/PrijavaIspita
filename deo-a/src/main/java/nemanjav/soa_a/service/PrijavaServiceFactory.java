package nemanjav.soa_a.service;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Bira verziju servisa za prijavu pri pokretanju servera:
 *
 *   -Dprijava.mode=none | pessimistic | optimistic   (podrazumevano pessimistic)
 *   -Dprijava.retries=10     ponovni pokušaji pri konfliktu verzije (optimistic)
 *   -Dprijava.isolation=READ_COMMITTED | REPEATABLE_READ | SERIALIZABLE
 *                            (podrazumevano nivo izolacije baze, u MySQL-u
 *                            REPEATABLE READ)
 *
 * Isto se može zadati promenljivama okruženja PRIJAVA_MODE, PRIJAVA_RETRIES
 * i PRIJAVA_ISOLATION.
 */
public final class PrijavaServiceFactory {

    private static final String MODE =
            setting("prijava.mode", "PRIJAVA_MODE", "pessimistic")
                    .toLowerCase();

    private static final int RETRIES = Integer.parseInt(
            setting("prijava.retries", "PRIJAVA_RETRIES", "10"));

    private static final String ISOLATION =
            setting("prijava.isolation", "PRIJAVA_ISOLATION", "")
                    .toUpperCase();

    private static PrijavaService instance;

    private PrijavaServiceFactory() {
    }

    private static String setting(String property, String env, String def) {
        String value = System.getProperty(property);

        if (value == null || value.isBlank()) {
            value = System.getenv(env);
        }

        return (value == null || value.isBlank()) ? def : value.trim();
    }

    public static synchronized PrijavaService get() {
        if (instance == null) {
            instance = switch (MODE) {
                case "none" -> new NoLockPrijavaService();
                case "pessimistic" -> new PessimisticPrijavaService();
                case "optimistic" -> new OptimisticPrijavaService(RETRIES);
                default -> throw new IllegalStateException(
                        "Nepoznat režim prijave: " + MODE
                                + " (none, pessimistic ili optimistic)");
            };

            // Neispravan nivo izolacije otkriva se odmah pri pokretanju.
            nivoIzolacije();
        }

        return instance;
    }

    public static String opis() {
        return "režim=" + MODE
                + ("optimistic".equals(MODE)
                        ? ", ponovni pokušaji=" + RETRIES : "")
                + ", izolacija="
                + (ISOLATION.isEmpty() ? "podrazumevana (baza)" : ISOLATION);
    }

    private static Integer nivoIzolacije() {
        return switch (ISOLATION) {
            case "" -> null;
            case "READ_UNCOMMITTED" -> Connection.TRANSACTION_READ_UNCOMMITTED;
            case "READ_COMMITTED" -> Connection.TRANSACTION_READ_COMMITTED;
            case "REPEATABLE_READ" -> Connection.TRANSACTION_REPEATABLE_READ;
            case "SERIALIZABLE" -> Connection.TRANSACTION_SERIALIZABLE;
            default -> throw new IllegalStateException(
                    "Nepoznat nivo izolacije: " + ISOLATION);
        };
    }

    // Poziva se pre početka transakcije; ako nivo nije zadat, ostaje
    // podrazumevani nivo baze. Hikari vraća nivo izolacije pri vraćanju
    // konekcije u pul.
    static void primeniIzolaciju(Connection con) throws SQLException {
        Integer nivo = nivoIzolacije();

        if (nivo != null) {
            con.setTransactionIsolation(nivo);
        }
    }
}
