import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// one SMS message for a customer, waiting to be sent
public class Notification {
    private String phone;
    private String message;
    private LocalDateTime time;

    public Notification(String phone, String message) {
        this.phone = phone;
        this.message = message;
        this.time = LocalDateTime.now();
    }

    public String getPhone() { return phone; }
    public String getMessage() { return message; }
    public LocalDateTime getTime() { return time; }

    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        return time.format(fmt) + " | SMS to " + phone + " | " + message;
    }
}
