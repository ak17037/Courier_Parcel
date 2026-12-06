import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// opens connections to the MySQL database
// if db.properties is missing or MySQL is not running, the program works OFFLINE (nothing is saved)
public class DBConnection {

    private static String url;
    private static String user;
    private static String password;
    private static boolean online = false;

    // reads db.properties and tries to connect once at start
    static void start() {
        Properties props = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("[DB] db.properties not found. Working OFFLINE, data will not be saved.");
            return;
        }
        url = props.getProperty("url");
        user = props.getProperty("user");
        password = props.getProperty("password");

        try (Connection con = get()) {
            online = true;
            System.out.println("[DB] Connected to MySQL.");
        } catch (SQLException e) {
            String reason = e.getMessage().lines().findFirst().orElse("unknown error");   // first line is enough
            System.out.println("[DB] Cannot connect to MySQL: " + reason);
            System.out.println("[DB] Working OFFLINE, data will not be saved.");
        }
    }

    // each caller gets its own connection, so threads never share one
    static Connection get() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    static boolean isOnline() { return online; }

    static void goOffline() { online = false; }

    // background threads must not print, so errors always go to the audit log
    // and are only shown on screen when the menu (main thread) caused them
    static void reportError(String whatFailed, SQLException e) {
        AuditLog.write("system", "Database error while " + whatFailed + ": " + e.getMessage());
        if (Thread.currentThread().getName().equals("main")) {
            System.out.println("[DB] Could not save (" + whatFailed + "): " + e.getMessage());
        }
    }
}
