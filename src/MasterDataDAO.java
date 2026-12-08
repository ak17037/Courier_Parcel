import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// SQL for the data that rarely changes: facilities, employees, vehicles and login users
public class MasterDataDAO {

    static void saveFacility(Facility f) {
        if (!DBConnection.isOnline()) return;
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("INSERT INTO facilities (id, name, city) VALUES (?, ?, ?)")) {
            ps.setInt(1, f.getId());
            ps.setString(2, f.getName());
            ps.setString(3, f.getCity());
            ps.executeUpdate();
        } catch (SQLException e) {
            DBConnection.reportError("saving facility " + f.getName(), e);
        }
    }

    // REPLACE = insert, or overwrite if the ID is already there (used when an employee moves facility)
    static void saveEmployee(Employee e) {
        if (!DBConnection.isOnline()) return;
        String sql = "REPLACE INTO employees (id, name, role, phone, facility_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, e.getId());
            ps.setString(2, e.getName());
            ps.setString(3, e.getRole());
            ps.setString(4, e.getPhone());
            ps.setInt(5, e.getFacility().getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            DBConnection.reportError("saving employee " + e.getName(), ex);
        }
    }

    static void deleteEmployee(Employee e) {
        if (!DBConnection.isOnline()) return;
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("DELETE FROM employees WHERE id = ?")) {
            ps.setInt(1, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            DBConnection.reportError("removing employee " + e.getName(), ex);
        }
    }

    // REPLACE = insert a new vehicle, or overwrite it if the number is already there (used for status changes)
    static void saveVehicle(Vehicle v) {
        if (!DBConnection.isOnline()) return;
        String sql = "REPLACE INTO vehicles (number, model, capacity, status) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getNumber());
            ps.setString(2, v.getModel());
            ps.setDouble(3, v.getCapacity());
            ps.setString(4, v.getStatus());
            ps.executeUpdate();
        } catch (SQLException e) {
            DBConnection.reportError("saving vehicle " + v.getNumber(), e);
        }
    }

    static void saveUser(String username, String salt, String hash, String role) {
        if (!DBConnection.isOnline()) return;
        String sql = "REPLACE INTO users (username, salt, password_hash, role) VALUES (?, ?, ?, ?)";
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, salt);
            ps.setString(3, hash);
            ps.setString(4, role);
            ps.executeUpdate();
        } catch (SQLException e) {
            DBConnection.reportError("saving user " + username, e);
        }
    }

    static ArrayList<Facility> loadFacilities() throws SQLException {
        ArrayList<Facility> list = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM facilities ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Facility(rs.getInt("id"), rs.getString("name"), rs.getString("city")));
            }
        }
        return list;
    }

    // facilities must be loaded first, each employee belongs to one
    static ArrayList<Employee> loadEmployees() throws SQLException {
        ArrayList<Employee> list = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM employees ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Facility f = Main.findFacility(rs.getInt("facility_id"));
                list.add(new Employee(rs.getInt("id"), rs.getString("name"), rs.getString("role"), rs.getString("phone"), f));
            }
        }
        return list;
    }

    static ArrayList<Vehicle> loadVehicles() throws SQLException {
        ArrayList<Vehicle> list = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM vehicles ORDER BY number");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Vehicle v = new Vehicle(rs.getString("number"), rs.getString("model"), rs.getDouble("capacity"));
                v.setStatus(rs.getString("status"));
                list.add(v);
            }
        }
        return list;
    }

    // fills the user lists inside Login
    static void loadUsers() throws SQLException {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM users");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Login.addUser(rs.getString("username"), rs.getString("salt"), rs.getString("password_hash"), rs.getString("role"));
            }
        }
    }
}
