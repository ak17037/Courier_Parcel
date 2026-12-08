import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// one step in a parcel's journey, e.g. "IN_TRANSIT, left Delhi Hub, done by staff"
public class TrackingEvent implements Comparable<TrackingEvent> {
    private static int counter = 0;

    private int number;       // 1, 2, 3... in the order the events were made
    private String waybill;
    private LocalDateTime time;
    private String status;
    private String remark;
    private String doneBy;    // the user who made this change

    public TrackingEvent(String waybill, String status, String remark, String doneBy) {
        this.number = nextNumber();
        this.waybill = waybill;
        this.time = LocalDateTime.now();
        this.status = status;
        this.remark = remark;
        this.doneBy = doneBy;
    }

    // used when loading a saved step from the database (keeps its old time)
    public TrackingEvent(String waybill, LocalDateTime time, String status, String remark, String doneBy) {
        this(waybill, status, remark, doneBy);
        this.time = time;
    }

    // synchronized so two threads never get the same number
    private static synchronized int nextNumber() {
        counter++;
        return counter;
    }

    // events are sorted by time, oldest first
    // if two events have the same time, the one made first comes first
    public int compareTo(TrackingEvent other) {
        int result = time.compareTo(other.time);
        if (result == 0) result = number - other.number;
        return result;
    }

    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return time.format(fmt) + " | " + status + " | " + remark + " (by " + doneBy + ")";
    }

    public int getNumber() { return number; }
    public String getWaybill() { return waybill; }
    public LocalDateTime getTime() { return time; }
    public String getStatus() { return status; }
    public String getRemark() { return remark; }
    public String getDoneBy() { return doneBy; }
}
