import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

// background thread that sends the SMS messages one by one
// (we have no real SMS service, so each message is written to notifications.log)
public class NotificationWorker extends Thread {

    static final String FILE_NAME = "notifications.log";
    private NotificationQueue queue;

    public NotificationWorker(NotificationQueue queue) {
        this.queue = queue;
        setName("sms-worker");
        setDaemon(true);    // daemon = stops by itself when the program ends
    }

    public void run() {
        while (true) {
            try {
                Notification n = queue.take();   // waits here until a message comes
                Thread.sleep(200);               // pretend that sending takes a moment
                saveToFile(n);
                queue.markSent();
            } catch (InterruptedException e) {
                return;    // someone asked this thread to stop
            }
        }
    }

    // nothing is printed on the screen, it would mix with the menu the user is typing in
    private void saveToFile(Notification n) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            out.println(n);
        } catch (IOException e) {
            AuditLog.write("system", "Could not send SMS to " + n.getPhone());
        }
    }
}
