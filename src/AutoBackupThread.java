import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// background thread that saves a copy of all parcels to backup.txt every few minutes
public class AutoBackupThread extends Thread {

    static final String FILE_NAME = "backup.txt";
    private static String lastBackup = "not yet";
    private static int backupCount = 0;
    private long everyMillis;

    public AutoBackupThread(long everyMillis) {
        this.everyMillis = everyMillis;
        setName("auto-backup");
        setDaemon(true);
    }

    public void run() {
        while (true) {
            try {
                Thread.sleep(everyMillis);
            } catch (InterruptedException e) {
                return;
            }
            saveNow();
        }
    }

    // also called by the menu when the user logs out
    static synchronized void saveNow() {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME))) {
            out.println("Backup made on " + now);
            out.println("waybill,sender,receiver,status,amount,payment");
            synchronized (Main.parcels) {
                for (Parcel p : Main.parcels) {
                    out.println(p.getWaybill() + "," + p.getSender().getName() + "," + p.getReceiver().getName() + ","
                            + p.getStatus() + "," + String.format("%.2f", p.getAmount()) + "," + p.getPaymentStatus());
                }
            }
            lastBackup = now;
            backupCount++;
        } catch (IOException e) {
            AuditLog.write("system", "Backup failed: " + e.getMessage());
        }
    }

    static synchronized String getLastBackup() { return lastBackup; }
    static synchronized int getBackupCount() { return backupCount; }
}
