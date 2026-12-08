import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

// every step of a parcel's journey is saved as one row in tracking_events
public class TrackingEventDAO {

    static void save(TrackingEvent e) {
        if (!DBConnection.isOnline()) return;
        String sql = "INSERT INTO tracking_events (waybill, event_time, status, remark, done_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.get(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getWaybill());
            ps.setTimestamp(2, Timestamp.valueOf(e.getTime()));
            ps.setString(3, e.getStatus());
            ps.setString(4, e.getRemark());
            ps.setString(5, e.getDoneBy());
            ps.executeUpdate();
        } catch (SQLException ex) {
            DBConnection.reportError("saving tracking step of " + e.getWaybill(), ex);
        }
    }

    // parcels must be loaded first, each event is added to its parcel's history
    static void loadIntoParcels() throws SQLException {
        try (Connection con = DBConnection.get();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM tracking_events ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Parcel p = Main.findParcel(rs.getString("waybill"));
                if (p == null) continue;
                p.addLoadedEvent(new TrackingEvent(rs.getString("waybill"), rs.getTimestamp("event_time").toLocalDateTime(),
                        rs.getString("status"), rs.getString("remark"), rs.getString("done_by")));
            }
        }
    }
}
