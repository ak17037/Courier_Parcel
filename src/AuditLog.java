import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

// keeps a record of who did what and when, in the file audit.log
public class AuditLog {

    static final String FILE_NAME = "audit.log";

    static void write(String action) {
        String user = Login.currentUser;
        if (user == null) user = "-";
        write(user, action);
    }

    // synchronized: background threads also write here, so only one may write at a time
    static synchronized void write(String user, String action) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        // true = add to the end of the file instead of overwriting it
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            out.println(LocalDateTime.now().format(fmt) + " | " + user + " | " + action);
        } catch (IOException e) {
            System.out.println("Could not write to audit log: " + e.getMessage());
        }
    }

    // prints the newest lines of the log, only the admin can see it
    static void showLast(int count) {
        if (!Login.isAdmin()) {
            System.out.println("Only admin can see the audit log.");
            return;
        }
        showFile(FILE_NAME, count);
    }

    // prints the last few lines of any log file
    static void showFile(String fileName, int count) {
        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = in.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("Nothing in " + fileName + " yet.");
            return;
        }

        int start = lines.size() - count;
        if (start < 0) start = 0;
        System.out.println("\nLast " + (lines.size() - start) + " lines of " + fileName + " (total " + lines.size() + "):");
        for (int i = start; i < lines.size(); i++) {
            System.out.println("  " + lines.get(i));
        }
    }
}
