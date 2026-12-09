import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// all the SQL for parcels
public class ParcelDAO {

    // saves a new parcel and the tracking steps it already has (the BOOKED step)
    static void insert(Parcel p) {
        if (!DBConnection.isOnline()) return;
        String sql = "INSERT INTO parcels (waybill, sender_id, receiver_id, from_id, to_id, weight, service, item_value, "
                + "amount, payment_method, paid, status, vehicle_number, booking_date, expected_date, coupon_code, discount) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getWaybill());
            ps.setInt(2, p.getSender().getId());
            ps.setInt(3, p.getReceiver().getId());
            ps.setInt(4, p.getFrom().getId());
            ps.setInt(5, p.getTo().getId());
            ps.setDouble(6, p.getWeight());
            ps.setString(7, p.getService());
            ps.setDouble(8, p.getItemValue());
            ps.setDouble(9, p.getAmount());
            ps.setString(10, p.getPaymentMethod());
            ps.setBoolean(11, p.isPaid());
            ps.setString(12, p.getStatus());
            ps.setString(13, p.getVehicleNumber());
            ps.setDate(14, Date.valueOf(p.getBookingDate()));
            ps.setDate(15, Date.valueOf(p.getExpectedDate()));
            ps.setString(16, p.getCouponCode());
            ps.setDouble(17, p.getDiscount());
            ps.executeUpdate();
        } catch (SQLException e) {
            DBConnection.reportError("saving parcel " + p.getWaybill(), e);
            return;
        }
        for (TrackingEvent e : p.getHistory()) {
            TrackingEventDAO.save(e);
        }
        p.setSavedInDb(true);   // from now on every status change is saved straight away
    }

    // saves the things that change after booking
    static void update(Parcel p) {
        if (!DBConnection.isOnline()) return;
        String sql = "UPDATE parcels SET status = ?, paid = ?, payment_method = ?, vehicle_number = ? WHERE waybill = ?";
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getStatus());
            ps.setBoolean(2, p.isPaid());
            ps.setString(3, p.getPaymentMethod());
            ps.setString(4, p.getVehicleNumber());
            ps.setString(5, p.getWaybill());
            ps.executeUpdate();
        } catch (SQLException e) {
            DBConnection.reportError("updating parcel " + p.getWaybill(), e);
        }
    }

    // customers and facilities must be loaded first
    static ArrayList<Parcel> loadAll() throws SQLException {
        ArrayList<Parcel> list = new ArrayList<>();
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM parcels ORDER BY waybill");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Parcel p = new Parcel(rs.getString("waybill"),
                        Main.findCustomer(rs.getInt("sender_id")), Main.findCustomer(rs.getInt("receiver_id")),
                        Main.findFacility(rs.getInt("from_id")), Main.findFacility(rs.getInt("to_id")),
                        rs.getDouble("weight"), rs.getString("service"), rs.getDouble("item_value"),
                        rs.getDouble("amount"), rs.getString("payment_method"), rs.getBoolean("paid"),
                        rs.getString("status"), rs.getString("vehicle_number"),
                        rs.getDate("booking_date").toLocalDate(), rs.getDate("expected_date").toLocalDate());
                if (rs.getString("coupon_code") != null) p.setCoupon(rs.getString("coupon_code"), rs.getDouble("discount"));
                list.add(p);
            }
        }
        return list;
    }
}
