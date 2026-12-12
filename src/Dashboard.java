import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;

// one screen that shows how the business is doing today, shown after login
public class Dashboard {

    static void show() {
        int bookedToday = 0;
        int onTheWay = 0;
        int delivered = 0;
        int delayed = 0;
        double pending = 0;
        for (Parcel p : Main.parcels) {
            String s = p.getStatus();
            if (p.getBookingDate().equals(LocalDate.now())) bookedToday++;
            if (s.equals("IN_TRANSIT") || s.equals("ARRIVED") || s.equals("OUT_FOR_DELIVERY")) onTheWay++;
            if (s.equals("DELIVERED")) delivered++;
            if (p.isDelayed()) delayed++;
            if (!p.isPaid() && !s.equals("CANCELLED")) pending = pending + p.getAmount();
        }

        int available = 0;
        for (Vehicle v : Main.vehicles) {
            if (v.getStatus().equals("Available")) available++;
        }

        System.out.println("\n=============== DASHBOARD ===============");
        System.out.println("Date: " + LocalDate.now() + "          User: " + Login.currentUser);
        System.out.println("-----------------------------------------");
        System.out.println("Parcels booked today : " + bookedToday);
        System.out.println("Parcels on the way   : " + onTheWay);
        System.out.println("Parcels delivered    : " + delivered);
        System.out.println("Delayed parcels      : " + delayed);
        System.out.printf("Payments pending     : Rs %.2f%n", pending);
        System.out.println("Vehicles available   : " + available + " of " + Main.vehicles.size());
        System.out.println("Open complaints      : " + ComplaintMenu.countOpen());
        System.out.println("Customer rating      : " + averageRating());
        showRecentActivity(5);
        System.out.println("Background jobs      :");
        System.out.println("   SMS sent / waiting : " + Main.notifications.getSent() + " / " + Main.notifications.getPending());
        System.out.println("   Vans on the road   : " + VanSimulator.getVansOnRoad());
        System.out.println("   Delay alerts sent  : " + Main.delayMonitor.getAlertsSent());
        System.out.println("   Last auto backup   : " + AutoBackupThread.getLastBackup());
        System.out.println("=========================================");
    }

    static String averageRating() {
        if (Main.feedbacks.isEmpty()) return "no ratings yet";
        int total = 0;
        for (Feedback f : Main.feedbacks) {
            total = total + f.getRating();
        }
        double avg = (double) total / Main.feedbacks.size();
        return String.format("%.1f / 5 (%d ratings)", avg, Main.feedbacks.size());
    }

    // newest tracking updates from all parcels together
    static void showRecentActivity(int count) {
        ArrayList<TrackingEvent> all = new ArrayList<>();
        for (Parcel p : Main.parcels) {
            all.addAll(p.getHistory());
        }
        System.out.println("Recent activity      :");
        if (all.isEmpty()) {
            System.out.println("   nothing yet");
            return;
        }
        Collections.sort(all);        // oldest first (uses compareTo of TrackingEvent)
        Collections.reverse(all);     // now newest first
        for (int i = 0; i < count && i < all.size(); i++) {
            TrackingEvent e = all.get(i);
            System.out.println("   " + e.getWaybill() + "  " + e.getStatus() + " - " + e.getRemark());
        }
    }
}
