import java.util.ArrayList;

// background thread that keeps checking for late parcels and sends a "sorry" SMS to the sender
public class DelayMonitorThread extends Thread {

    private long checkEveryMillis;
    private ArrayList<String> alreadyAlerted = new ArrayList<>();   // so each parcel gets only one alert
    private int alertsSent = 0;

    public DelayMonitorThread(long checkEveryMillis) {
        this.checkEveryMillis = checkEveryMillis;
        setName("delay-monitor");
        setDaemon(true);
    }

    public void run() {
        while (true) {
            checkNow();
            try {
                Thread.sleep(checkEveryMillis);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    void checkNow() {
        // lock the list so the menu cannot add a parcel while we are going through it
        synchronized (Main.parcels) {
            for (Parcel p : Main.parcels) {
                if (p.isDelayed() && !alreadyAlerted.contains(p.getWaybill())) {
                    alreadyAlerted.add(p.getWaybill());
                    Main.notifications.add(new Notification(p.getSender().getPhone(), "Sorry! Parcel "
                            + p.getWaybill() + " is late. It was expected on " + p.getExpectedDate() + "."));
                    AuditLog.write("system", "Delay alert sent for " + p.getWaybill());
                    addAlert();
                }
            }
        }
    }

    private synchronized void addAlert() { alertsSent++; }
    public synchronized int getAlertsSent() { return alertsSent; }
}
