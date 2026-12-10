import java.time.LocalDate;
import java.util.ArrayList;

public class Parcel {
    private String waybill;
    private Customer sender;
    private Customer receiver;
    private Facility from;
    private Facility to;
    private double weight;
    private String service;        // Express, Standard or Economy
    private double itemValue;      // value of the item for insurance (0 = no insurance)
    private double amount;
    private String paymentMethod;  // Cash, UPI or Card
    private boolean paid;
    private String status;         // BOOKED, IN_TRANSIT, ARRIVED, OUT_FOR_DELIVERY, DELIVERED, RETURNED, CANCELLED
    private String vehicleNumber;
    private LocalDate bookingDate;
    private LocalDate expectedDate;
    private String couponCode;      // null if no coupon was used
    private double discount;
    private ArrayList<TrackingEvent> history = new ArrayList<>();
    private boolean savedInDb = false;   // true once the parcel row is in the database

    // a new booking
    public Parcel(String waybill, Customer sender, Customer receiver, Facility from, Facility to, double weight,
                  String service, double itemValue, double amount, String paymentMethod, boolean paid) {
        this(waybill, sender, receiver, from, to, weight, service, itemValue, amount, paymentMethod, paid,
                "BOOKED", null, LocalDate.now(), LocalDate.now().plusDays(PriceCalculator.deliveryDays(service)));
        this.savedInDb = false;   // ParcelDAO.insert() saves it after booking is complete
        setStatus("BOOKED", "Booked at " + from.getName());
    }

    // a parcel loaded from the database: no new tracking step and no SMS
    public Parcel(String waybill, Customer sender, Customer receiver, Facility from, Facility to, double weight,
                  String service, double itemValue, double amount, String paymentMethod, boolean paid,
                  String status, String vehicleNumber, LocalDate bookingDate, LocalDate expectedDate) {
        this.waybill = waybill;
        this.sender = sender;
        this.receiver = receiver;
        this.from = from;
        this.to = to;
        this.weight = weight;
        this.service = service;
        this.itemValue = itemValue;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paid = paid;
        this.status = status;
        this.vehicleNumber = vehicleNumber;
        this.bookingDate = bookingDate;
        this.expectedDate = expectedDate;
        this.savedInDb = true;
    }

    // changes the status (done by the logged in user)
    public void setStatus(String status, String remark) {
        String user = Login.currentUser;
        if (user == null) user = "system";
        setStatus(status, remark, user);
    }

    // synchronized: a van thread and the menu may change the same parcel at the same time
    public synchronized void setStatus(String status, String remark, String doneBy) {
        this.status = status;
        TrackingEvent event = new TrackingEvent(waybill, status, remark, doneBy);
        history.add(event);
        if (savedInDb) {
            TrackingEventDAO.save(event);
            ParcelDAO.update(this);
        }
        AuditLog.write(doneBy, "Parcel " + waybill + " is now " + status);
        Main.notifications.add(new Notification(receiver.getPhone(),
                "Parcel " + waybill + " is now " + status + ": " + remark));
    }

    // changes the status only if nobody else changed it first, returns false if it was already changed
    public synchronized boolean changeStatus(String expected, String status, String remark, String doneBy) {
        if (!this.status.equals(expected)) return false;
        setStatus(status, remark, doneBy);
        return true;
    }

    // a parcel is late if it is still on the way after the expected date
    public boolean isDelayed() {
        String s = getStatus();
        if (s.equals("DELIVERED") || s.equals("RETURNED") || s.equals("CANCELLED")) return false;
        return LocalDate.now().isAfter(expectedDate);
    }

    public String getPaymentStatus() {
        String s = getStatus();
        if (s.equals("CANCELLED") && paid) return "Refunded";
        if (s.equals("CANCELLED")) return "Cancelled";
        if (paid) return "Paid";
        return "Pending";
    }

    public String getWaybill() { return waybill; }
    public Customer getSender() { return sender; }
    public Customer getReceiver() { return receiver; }
    public Facility getFrom() { return from; }
    public Facility getTo() { return to; }
    public double getWeight() { return weight; }
    public String getService() { return service; }
    public double getItemValue() { return itemValue; }
    public double getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public boolean isPaid() { return paid; }
    public synchronized String getStatus() { return status; }
    public String getVehicleNumber() { return vehicleNumber; }
    public LocalDate getBookingDate() { return bookingDate; }
    public LocalDate getExpectedDate() { return expectedDate; }
    public String getCouponCode() { return couponCode; }
    public double getDiscount() { return discount; }
    // gives a copy, so nobody reads the list while a thread is adding to it
    public synchronized ArrayList<TrackingEvent> getHistory() { return new ArrayList<>(history); }

    public void setPaid(boolean paid) { this.paid = paid; }
    public void setPaymentMethod(String method) { this.paymentMethod = method; }
    public void setVehicleNumber(String number) { this.vehicleNumber = number; }

    public synchronized void addLoadedEvent(TrackingEvent e) { history.add(e); }

    public synchronized void setSavedInDb(boolean saved) { this.savedInDb = saved; }

    public void setCoupon(String code, double discount) {
        this.couponCode = code;
        this.discount = discount;
    }
}
