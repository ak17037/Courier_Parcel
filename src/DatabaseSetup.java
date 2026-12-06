import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

// makes the tables the first time the program runs (IF NOT EXISTS = skip if already there)
public class DatabaseSetup {

    static void createTables() throws SQLException {
        String[] tables = {
            "CREATE TABLE IF NOT EXISTS users (username VARCHAR(30) PRIMARY KEY, salt CHAR(32), "
                + "password_hash CHAR(64), role VARCHAR(10))",
            "CREATE TABLE IF NOT EXISTS facilities (id INT PRIMARY KEY, name VARCHAR(50), city VARCHAR(40))",
            "CREATE TABLE IF NOT EXISTS customers (id INT PRIMARY KEY, name VARCHAR(50), phone CHAR(10), city VARCHAR(40))",
            "CREATE TABLE IF NOT EXISTS employees (id INT PRIMARY KEY, name VARCHAR(50), role VARCHAR(20), "
                + "phone CHAR(10), facility_id INT, FOREIGN KEY (facility_id) REFERENCES facilities(id))",
            "CREATE TABLE IF NOT EXISTS vehicles (number VARCHAR(12) PRIMARY KEY, model VARCHAR(40), "
                + "capacity DOUBLE, status VARCHAR(15))",
            "CREATE TABLE IF NOT EXISTS parcels (waybill VARCHAR(12) PRIMARY KEY, sender_id INT, receiver_id INT, "
                + "from_id INT, to_id INT, weight DOUBLE, service VARCHAR(10), item_value DOUBLE, amount DOUBLE, "
                + "payment_method VARCHAR(10), paid BOOLEAN, status VARCHAR(20), vehicle_number VARCHAR(12), "
                + "booking_date DATE, expected_date DATE, coupon_code VARCHAR(20), discount DOUBLE, "
                + "FOREIGN KEY (sender_id) REFERENCES customers(id), FOREIGN KEY (receiver_id) REFERENCES customers(id), "
                + "FOREIGN KEY (from_id) REFERENCES facilities(id), FOREIGN KEY (to_id) REFERENCES facilities(id))",
            "CREATE TABLE IF NOT EXISTS tracking_events (id INT AUTO_INCREMENT PRIMARY KEY, waybill VARCHAR(12), "
                + "event_time DATETIME, status VARCHAR(20), remark VARCHAR(200), done_by VARCHAR(30), "
                + "FOREIGN KEY (waybill) REFERENCES parcels(waybill))"
        };
        try (Connection con = DBConnection.get(); Statement st = con.createStatement()) {
            for (String sql : tables) {
                st.executeUpdate(sql);
            }
        }
    }
}
