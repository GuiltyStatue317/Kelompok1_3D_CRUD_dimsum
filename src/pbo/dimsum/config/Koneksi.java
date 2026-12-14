package pbo.dimsum.config;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class Koneksi {

    private static final String HOST = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "db_crud_dimsum";
    private static final String URL = HOST + DB_NAME;
    private static final String USR = "root";
    private static final String PAW = "";

    private static boolean isInitialized = false;
    private static Consumer<String> queryListener;

    private Koneksi() {
    }

    public static void setQueryListener(Consumer<String> listener) {
        queryListener = listener;
    }

    private static void catatQuery(String sql) {
        if (queryListener != null && sql != null) {
            String waktu = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            queryListener.accept("[" + waktu + "] " + sql.replaceAll("\\s+", " ").trim());
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!isInitialized) {
            initDatabaseIfNeeded();
            isInitialized = true;
        }
        Connection rawConn = DriverManager.getConnection(URL, USR, PAW);
        return bungkusDenganLogger(rawConn);
    }

    private static Connection bungkusDenganLogger(Connection conn) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if ("prepareStatement".equals(method.getName()) && args != null && args.length > 0) {
                        String sql = String.valueOf(args[0]);
                        PreparedStatement ps = (PreparedStatement) method.invoke(conn, args);
                        return bungkusPreparedStatement(ps, sql);
                    }
                    if ("createStatement".equals(method.getName())) {
                        Statement st = (Statement) method.invoke(conn, args);
                        return bungkusStatement(st);
                    }
                    return method.invoke(conn, args);
                }
        );
    }

    private static PreparedStatement bungkusPreparedStatement(PreparedStatement ps, String sql) {
        Map<Integer, Object> params = new TreeMap<>();
        return (PreparedStatement) Proxy.newProxyInstance(
                PreparedStatement.class.getClassLoader(),
                new Class<?>[]{PreparedStatement.class},
                (proxy, method, args) -> {
                    String nama = method.getName();
                    if (nama.startsWith("set") && args != null && args.length >= 2 && args[0] instanceof Integer) {
                        params.put((Integer) args[0], args[1]);
                    } else if (nama.startsWith("execute")) {
                        String infoParam = params.isEmpty() ? "" : " | Params: " + params.values();
                        catatQuery(sql + infoParam);
                    }
                    return method.invoke(ps, args);
                }
        );
    }

    private static Statement bungkusStatement(Statement st) {
        return (Statement) Proxy.newProxyInstance(
                Statement.class.getClassLoader(),
                new Class<?>[]{Statement.class},
                (proxy, method, args) -> {
                    if (method.getName().startsWith("execute") && args != null && args.length > 0) {
                        catatQuery(String.valueOf(args[0]));
                    }
                    return method.invoke(st, args);
                }
        );
    }

    private static void initDatabaseIfNeeded() {
        try (Connection conn = DriverManager.getConnection(HOST, USR, PAW);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
            stmt.executeUpdate("USE " + DB_NAME);

            ResultSet rs = stmt.executeQuery("SHOW TABLES LIKE 'users'");
            if (rs.next()) {
                return;
            }

            InputStream is = Koneksi.class.getResourceAsStream("/resources/database.sql");
            if (is == null) {
                System.err.println("File database.sql tidak ditemukan di folder resources.");
                return;
            }

            String sqlScript = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                    .lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty()
                            && !line.startsWith("--")
                            && !line.startsWith("/*")
                            && !line.equalsIgnoreCase("START TRANSACTION;")
                            && !line.equalsIgnoreCase("COMMIT;"))
                    .collect(Collectors.joining("\n"));

            for (String query : sqlScript.split(";")) {
                if (!query.trim().isEmpty()) {
                    stmt.executeUpdate(query.trim());
                }
            }

            System.out.println("Database " + DB_NAME + " berhasil dibuat.");

        } catch (Exception e) {
            System.err.println("Gagal inisialisasi database: " + e.getMessage());
        }
    }
}
