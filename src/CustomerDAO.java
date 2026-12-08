import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// DAO = Data Access Object: all the SQL for customers is kept here
public class CustomerDAO {

    static void save(Customer c) {
        if (!DBConnection.isOnline()) return;
        String sql = "INSERT INTO customers (id, name, phone, city) VALUES (?, ?, ?, ?)";
        // PreparedStatement fills the ? safely, so a name like O'Brien cannot break the SQL
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, c.getId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getCity());
            ps.executeUpdate();
        } catch (SQLException e) {
            DBConnection.reportError("saving customer " + c.getName(), e);
        }
    }

    static ArrayList<Customer> loadAll() throws SQLException {
        ArrayList<Customer> list = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM customers ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Customer(rs.getInt("id"), rs.getString("name"), rs.getString("phone"), rs.getString("city")));
            }
        }
        return list;
    }
}
