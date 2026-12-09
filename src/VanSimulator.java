// one thread for each dispatched parcel: it "drives" the van and
// marks the parcel ARRIVED when the trip time is over
public class VanSimulator extends Thread {

    static final int SECONDS_PER_ROAD_HOUR = 2;   // demo speed: 1 hour on the road = 2 real seconds
    private static int vansOnRoad = 0;

    private Parcel parcel;
    private String vehicleNumber;
    private int hours;

    public VanSimulator(Parcel parcel, String vehicleNumber, int hours) {
        this.parcel = parcel;
        this.vehicleNumber = vehicleNumber;
        this.hours = hours;
        setName("van-" + vehicleNumber + "-" + parcel.getWaybill());
        setDaemon(true);
        changeCount(1);
    }

    public void run() {
        try {
            Thread.sleep(hours * SECONDS_PER_ROAD_HOUR * 1000L);
            // only changes it if nobody marked it arrived by hand in the meantime
            parcel.changeStatus("IN_TRANSIT", "ARRIVED", "Reached " + parcel.getTo().getName(), "van " + vehicleNumber);
        } catch (InterruptedException e) {
            // trip stopped, the parcel stays IN_TRANSIT and can be marked arrived by hand
        } finally {
            changeCount(-1);
        }
    }

    // static synchronized: all van threads share this one counter
    private static synchronized void changeCount(int change) { vansOnRoad = vansOnRoad + change; }
    static synchronized int getVansOnRoad() { return vansOnRoad; }
}
