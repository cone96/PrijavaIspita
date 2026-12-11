package nemanjav.soa_a.loadtest;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import nemanjav.soa_a.dao.ResourcesManager;

/**
 * Klijent za opterećenje: istovremeno šalje N zahteva za prijavu ispita
 * (ExecutorService + CountDownLatch), pa proverava stanje u bazi.
 *
 * Server mora biti pokrenut posebno. Klijent sam priprema podatke u bazi
 * (JDBC), pa isti klijent radi i nad Delom A i nad Delom B.
 *
 * Argumenti (sve opciono):
 *   --base=http://localhost:8080/api   adresa servisa
 *   --label=A-pesimisticka              oznaka verzije; rezultati idu u loadtest-<label>.md
 *   --index=368/2026                    broj indeksa u nazivima test podataka
 *   --scenario=all|capacity|balance|limit
 *   --requests=50                       broj istovremenih zahteva (min. 50)
 *   --repeat=1                          koliko puta ponoviti svaki scenario
 */
public class LoadTestClient {

    // Poslovna pravila za c = 8.
    static final BigDecimal FEE = new BigDecimal("1300.00");
    static final int HALL_CAPACITY = 28;
    static final int MAX_PER_ROK = 6;

    // Broj indeksa koji ulazi u sve nazive test podataka (--index=...).
    static String index = "368/2026";
    static final java.util.concurrent.atomic.AtomicInteger COUNTER =
            new java.util.concurrent.atomic.AtomicInteger();

    record Reply(int status, boolean deadlock, String reason, String error) { }

    record Burst(int sent, int created, int conflict, int deadlock,
                 int other, String otherInfo, String reasons, long ms) { }

    record Result(String scenario, int run, Burst burst, int expectedCreated,
                  String state, List<String> anomalies) { }

    public static void main(String[] args) throws Exception {

        Map<String, String> opts = parseArgs(args);

        String base = opts.getOrDefault("base", "http://localhost:8080/api");
        String label = opts.getOrDefault("label", "bez-oznake");
        String scenario = opts.getOrDefault("scenario", "all");
        index = opts.getOrDefault("index", index);
        int requests = Integer.parseInt(opts.getOrDefault("requests", "50"));
        int repeat = Integer.parseInt(opts.getOrDefault("repeat", "1"));

        if (requests < 50) {
            System.out.println("Upozorenje: zadatak traži najmanje 50 zahteva.");
        }

        List<String> scenarios = scenario.equals("all")
                ? List.of("capacity", "balance", "limit")
                : List.of(scenario);

        HttpClient http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        List<Result> results = new ArrayList<>();

        try {
            for (String sc : scenarios) {
                for (int run = 1; run <= repeat; run++) {
                    System.out.println("Scenario " + sc + ", pokušaj " + run
                            + " ...");

                    results.add(switch (sc) {
                        case "capacity" -> capacityScenario(http, base, requests, run);
                        case "balance" -> balanceScenario(http, base, requests, run);
                        case "limit" -> limitScenario(http, base, requests, run);
                        default -> throw new IllegalArgumentException(
                                "Nepoznat scenario: " + sc);
                    });
                }
            }
        } finally {
            ResourcesManager.close();
        }

        report(label, results);
    }

    // ------------------------------------------------------------------
    // Scenariji
    // ------------------------------------------------------------------

    // 50 različitih studenata prijavljuje isti ispit (jedna sala, 28 mesta).
    static Result capacityScenario(HttpClient http, String base, int n, int run)
            throws Exception {

        BigDecimal start = new BigDecimal("5000.00");
        long ispit;
        List<Long> students = new ArrayList<>();

        try (Connection con = ResourcesManager.getConnection()) {
            long rok = createRok(con);
            long sala = createSala(con, HALL_CAPACITY);
            ispit = createIspit(con, rok, sala);

            for (int i = 0; i < n; i++) {
                students.add(createStudent(con, start));
            }
        }

        List<String> bodies = new ArrayList<>();
        for (long student : students) {
            bodies.add(body(student, ispit));
        }

        Burst burst = fire(http, base, bodies);

        List<String> anomalies = new ArrayList<>();
        String state;

        try (Connection con = ResourcesManager.getConnection()) {

            long active = scalar(con,
                    "SELECT COUNT(*) FROM prijava WHERE ispit_id = ? "
                            + "AND status_prijave = 'PRIJAVLJEN'", ispit);

            long counter = scalar(con,
                    "SELECT broj_prijavljenih FROM ispit WHERE id = ?", ispit);

            long maxHall = scalar(con,
                    "SELECT COALESCE(MAX(c), 0) FROM (SELECT COUNT(*) AS c "
                            + "FROM prijava WHERE ispit_id = ? "
                            + "AND status_prijave = 'PRIJAVLJEN' "
                            + "GROUP BY sala_id) t", ispit);

            String ids = students.stream().map(String::valueOf)
                    .collect(Collectors.joining(","));

            BigDecimal sumBalance = decimal(con,
                    "SELECT SUM(stanje_racuna) FROM student WHERE id IN ("
                            + ids + ")");

            long negative = scalar(con,
                    "SELECT COUNT(*) FROM student WHERE id IN (" + ids
                            + ") AND stanje_racuna < 0");

            BigDecimal expectedSum = start.multiply(BigDecimal.valueOf(n))
                    .subtract(FEE.multiply(BigDecimal.valueOf(active)));

            if (active > HALL_CAPACITY) {
                anomalies.add("prekoračen kapacitet: " + active
                        + " prijava na " + HALL_CAPACITY + " mesta");
            }
            if (maxHall > HALL_CAPACITY) {
                anomalies.add("sala preopterećena: " + maxHall);
            }
            if (counter != active) {
                anomalies.add("brojač (" + counter + ") ≠ prijave (" + active + ")");
            }
            if (burst.created() != active) {
                anomalies.add("201 odgovora (" + burst.created()
                        + ") ≠ prijava u bazi (" + active + ")");
            }
            if (negative > 0) {
                anomalies.add("negativno stanje kod " + negative + " studenata");
            }
            if (sumBalance.compareTo(expectedSum) != 0) {
                anomalies.add("zbir stanja " + sumBalance + " ≠ očekivano "
                        + expectedSum);
            }

            BigDecimal charged = start.multiply(BigDecimal.valueOf(n))
                    .subtract(sumBalance);

            state = "prijava=" + active + ", brojač=" + counter
                    + ", maks. u sali=" + maxHall + "/" + HALL_CAPACITY
                    + ", naplaćeno=" + charged + " (očekivano "
                    + FEE.multiply(BigDecimal.valueOf(active)) + ")"
                    + ", zbir stanja=" + sumBalance;
        }

        if (burst.other() > 0) {
            anomalies.add(burst.other() + " zahteva bez 201/409 (" + burst.otherInfo() + ")");
        }

        return new Result("capacity", run, burst, Math.min(n, HALL_CAPACITY),
                state, anomalies);
    }

    // Jedan student sa 3900 din. šalje n prijava na različite ispite:
    // najviše 3 smeju da uspeju, stanje ne sme otići u minus.
    static Result balanceScenario(HttpClient http, String base, int n, int run)
            throws Exception {

        return oneStudentManyExams(http, base, n, run, "balance",
                FEE.multiply(BigDecimal.valueOf(3)), 3);
    }

    // Jedan student sa dovoljno novca šalje n prijava u istom roku:
    // najviše 6 sme da uspe (dodatno pravilo).
    static Result limitScenario(HttpClient http, String base, int n, int run)
            throws Exception {

        return oneStudentManyExams(http, base, n, run, "limit",
                new BigDecimal("100000.00"), MAX_PER_ROK);
    }

    private static Result oneStudentManyExams(HttpClient http, String base,
            int n, int run, String name, BigDecimal start, int expectedMax)
            throws Exception {

        long student;
        List<Long> exams = new ArrayList<>();

        try (Connection con = ResourcesManager.getConnection()) {
            long rok = createRok(con);
            long sala = createSala(con, HALL_CAPACITY);

            for (int i = 0; i < n; i++) {
                exams.add(createIspit(con, rok, sala));
            }

            student = createStudent(con, start);
        }

        List<String> bodies = new ArrayList<>();
        for (long exam : exams) {
            bodies.add(body(student, exam));
        }

        Burst burst = fire(http, base, bodies);

        List<String> anomalies = new ArrayList<>();
        String state;

        try (Connection con = ResourcesManager.getConnection()) {

            long active = scalar(con,
                    "SELECT COUNT(*) FROM prijava WHERE student_id = ? "
                            + "AND status_prijave = 'PRIJAVLJEN'", student);

            BigDecimal balance = decimal(con,
                    "SELECT stanje_racuna FROM student WHERE id = ?", student);

            BigDecimal expectedBalance = start
                    .subtract(FEE.multiply(BigDecimal.valueOf(active)));

            if (active > expectedMax) {
                anomalies.add("previše prijava: " + active + " (dozvoljeno "
                        + expectedMax + ")");
            }
            if (balance.signum() < 0) {
                anomalies.add("stanje računa u minusu: " + balance);
            }
            if (balance.compareTo(expectedBalance) != 0) {
                anomalies.add("stanje " + balance + " ≠ očekivano "
                        + expectedBalance);
            }
            if (burst.created() != active) {
                anomalies.add("201 odgovora (" + burst.created()
                        + ") ≠ prijava u bazi (" + active + ")");
            }

            BigDecimal charged = start.subtract(balance);

            state = "prijava=" + active + ", stanje=" + balance
                    + ", naplaćeno=" + charged + " (očekivano "
                    + FEE.multiply(BigDecimal.valueOf(active)) + ")";
        }

        if (burst.other() > 0) {
            anomalies.add(burst.other() + " zahteva bez 201/409 (" + burst.otherInfo() + ")");
        }

        return new Result(name, run, burst, Math.min(n, expectedMax),
                state, anomalies);
    }

    // ------------------------------------------------------------------
    // Slanje zahteva
    // ------------------------------------------------------------------

    // Svi zahtevi kreću istovremeno: niti se pripreme (warm-up otvara
    // HTTP i DB konekcije), čekaju na zasun, pa ga glavna nit otpusti.
    static Burst fire(HttpClient http, String base, List<String> bodies)
            throws Exception {

        int n = bodies.size();

        ExecutorService pool = Executors.newFixedThreadPool(n);
        CountDownLatch ready = new CountDownLatch(n);
        CountDownLatch go = new CountDownLatch(1);

        List<Future<Reply>> futures = new ArrayList<>();

        for (String body : bodies) {
            Callable<Reply> task = () -> {
                try {
                    warmUp(http, base);
                } catch (Exception ignored) {
                    // warm-up nije bitan za rezultat
                }
                ready.countDown();
                go.await();
                return post(http, base + "/prijave", body);
            };
            futures.add(pool.submit(task));
        }

        ready.await();
        long t0 = System.nanoTime();
        go.countDown();

        int created = 0;
        int conflict = 0;
        int deadlock = 0;
        int other = 0;
        Map<String, Integer> otherCounts = new HashMap<>();
        Map<String, Integer> reasonCounts = new TreeMap<>();

        for (Future<Reply> future : futures) {
            Reply reply = future.get();

            if (reply.status() == 201) {
                created++;
            } else if (reply.status() == 409 && reply.deadlock()) {
                deadlock++;
                reasonCounts.merge(reply.reason(), 1, Integer::sum);
            } else if (reply.status() == 409) {
                conflict++;
                reasonCounts.merge(reply.reason(), 1, Integer::sum);
            } else {
                other++;
                String key = reply.status() > 0
                        ? String.valueOf(reply.status())
                        : String.valueOf(reply.error());
                otherCounts.merge(key, 1, Integer::sum);
            }
        }

        long ms = (System.nanoTime() - t0) / 1_000_000;
        pool.shutdown();

        Set<String> info = new TreeSet<>();
        otherCounts.forEach((k, v) -> info.add(k + " x" + v));

        String reasons = reasonCounts.entrySet().stream()
                .map(e -> e.getKey() + " x" + e.getValue())
                .collect(Collectors.joining(", "));

        return new Burst(n, created, conflict, deadlock, other,
                String.join(", ", info), reasons, ms);
    }

    private static void warmUp(HttpClient http, String base) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/studenti/0"))
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();

        http.send(request, HttpResponse.BodyHandlers.discarding());
    }

    private static Reply post(HttpClient http, String url, String body) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response =
                    http.send(request, HttpResponse.BodyHandlers.ofString());

            String text = response.body();
            boolean deadlock = response.statusCode() == 409
                    && text.contains("istovremenih");

            return new Reply(response.statusCode(), deadlock,
                    response.statusCode() == 409 ? reason(text) : null, null);

        } catch (Exception e) {
            return new Reply(-1, false, null, e.getClass().getSimpleName());
        }
    }

    // Razvrstava 409 odgovor po poruci greške koju vraća server.
    private static String reason(String text) {
        if (text.contains("istovremenih")) {
            return "konflikt (verzija/deadlock)";
        }
        if (text.contains("popunjena") || text.contains("slobodnog mesta")) {
            return "kapacitet";
        }
        if (text.contains("maksimalnih")) {
            return "limit 6 po roku";
        }
        if (text.contains("sredstava") || text.contains("zadužiti")) {
            return "nedovoljno sredstava";
        }
        if (text.contains("već prijavio")) {
            return "duplikat prijave";
        }
        return "ostalo 409";
    }

    private static String body(long studentId, long ispitId) {
        return "{\"studentId\":" + studentId + ",\"ispitId\":" + ispitId + "}";
    }

    // ------------------------------------------------------------------
    // Priprema podataka i provere (JDBC)
    // ------------------------------------------------------------------

    private static String random9() {
        return String.format("%09d",
                ThreadLocalRandom.current().nextInt(1_000_000_000));
    }

    private static long createRok(Connection con) throws SQLException {
        LocalDate today = LocalDate.now();

        return insert(con,
                "INSERT INTO ispitni_rok (naziv, datum_pocetka, datum_zavrsetka, "
                        + "datum_pocetka_prijave, datum_zavrsetka_prijave) "
                        + "VALUES (?, ?, ?, ?, ?)",
                "LT " + index,
                today.plusDays(30), today.plusDays(45),
                today.minusDays(5), today.plusDays(20));
    }

    private static long createSala(Connection con, int capacity)
            throws SQLException {
        return insert(con,
                "INSERT INTO sala (oznaka, kapacitet) VALUES (?, ?)",
                "T" + random9(), capacity);
    }

    private static long createIspit(Connection con, long rokId, long salaId)
            throws SQLException {

        long id = insert(con,
                "INSERT INTO ispit (naziv, termin, ispitni_rok_id, nastavnik, "
                        + "broj_prijavljenih) VALUES (?, ?, ?, ?, 0)",
                "Ispit " + index + " #" + COUNTER.incrementAndGet(),
                LocalDateTime.now().plusDays(30), rokId,
                "Nastavnik " + index);

        insert(con,
                "INSERT INTO ispit_sala (ispit_id, sala_id) VALUES (?, ?)",
                id, salaId);

        return id;
    }

    private static long createStudent(Connection con, BigDecimal balance)
            throws SQLException {
        return insert(con,
                "INSERT INTO student (ime, prezime, br_ind, stanje_racuna) "
                        + "VALUES (?, ?, ?, ?)",
                "Student " + index, "LT #" + COUNTER.incrementAndGet(),
                "T" + random9(), balance);
    }

    // Vraća generisani id; za tabelu bez auto-increment kolone vraća 0.
    private static long insert(Connection con, String sql, Object... params)
            throws SQLException {

        try (PreparedStatement ps =
                     con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private static long scalar(Connection con, String sql, Object... params)
            throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        }
    }

    private static BigDecimal decimal(Connection con, String sql,
                                      Object... params) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal value = rs.getBigDecimal(1);
                    return value != null ? value : BigDecimal.ZERO;
                }
                return BigDecimal.ZERO;
            }
        }
    }

    // ------------------------------------------------------------------
    // Izveštaj
    // ------------------------------------------------------------------

    private static void report(String label, List<Result> results)
            throws Exception {

        String header =
                "| Verzija | Scenario | Pokušaj | Poslato | 201 | 409 | "
                        + "409 konflikt | Ostalo | Očekivano 201 | "
                        + "Trajanje (ms) | Razlozi 409 | Stanje u bazi | Ocena |\n"
                        + "|---|---|---|---|---|---|---|---|---|---|---|---|---|\n";

        StringBuilder rows = new StringBuilder();
        int failed = 0;

        for (Result r : results) {
            Burst b = r.burst();

            String verdict = r.anomalies().isEmpty()
                    ? "OK"
                    : "GREŠKA: " + String.join("; ", r.anomalies());

            if (!r.anomalies().isEmpty()) {
                failed++;
            }

            rows.append("| ").append(label)
                    .append(" | ").append(r.scenario())
                    .append(" | ").append(r.run())
                    .append(" | ").append(b.sent())
                    .append(" | ").append(b.created())
                    .append(" | ").append(b.conflict())
                    .append(" | ").append(b.deadlock())
                    .append(" | ").append(b.other())
                    .append(" | ").append(r.expectedCreated())
                    .append(" | ").append(b.ms())
                    .append(" | ").append(b.reasons().isEmpty() ? "-" : b.reasons())
                    .append(" | ").append(r.state())
                    .append(" | ").append(verdict)
                    .append(" |\n");
        }

        System.out.println();
        System.out.print(header);
        System.out.print(rows);
        System.out.println();
        System.out.println("Pokušaja sa greškom: " + failed + " od "
                + results.size());

        Path file = Path.of("loadtest-" + label + ".md");
        boolean isNew = !Files.exists(file);

        Files.writeString(file, (isNew ? header : "") + rows,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);

        System.out.println("Rezultati dodati u " + file.toAbsolutePath());
    }

    private static Map<String, String> parseArgs(String[] args) {
        Map<String, String> opts = new HashMap<>();

        for (String arg : args) {
            if (arg.startsWith("--") && arg.contains("=")) {
                int eq = arg.indexOf('=');
                opts.put(arg.substring(2, eq), arg.substring(eq + 1));
            }
        }

        return opts;
    }
}
