# Team Division

**Course:** 25CSE0202 – Programming in Java
**Institution:** Chitkara University
**Lead Member:** Vishavjeet Singh Chauhan (Roll No: 2510992871 | Section: G8)

The 50 classes keep **each member's original 22-class files and theme intact**, with the heavier algorithms, database infrastructure, and concurrency placed in **Member 1** and **Member 3**.

| Member | Original Theme Preserved | Harder Parts Included |
|---|---|---|
| Member 1 | People, places, login & validation (`Customer*`, `Facility*`, `Login`, `Validator`, `Main`) | Dijkstra (`RouteFinder`, `RoadNetwork`, `RouteMenu`), MySQL setup/loading (`DBConnection`, `DatabaseSetup`, `DataLoader`, `MasterDataDAO`, `CustomerDAO`), Salted SHA-256 (`PasswordHasher`), Levenshtein DP (`SmartSearch`) |
| Member 2 | Moving the parcel & after-delivery (`Vehicle*`, `TrackingMenu`, `Complaint*`, `Feedback*`, `Parcel`) | All multithreading (`VanSimulator`, `DelayMonitorThread`, `AutoBackupThread`, `NotificationQueue`, `NotificationWorker` with `wait()`/`notifyAll()`), `TrackingEvent` (`Comparable`), `TrackingEventDAO`, `Dashboard`, `AuditLog`, `DeliveryPlanner` |
| Member 3 | Money, booking & reports (`ParcelMenu`, `PriceCalculator`, `PaymentMenu`, `Invoice`, `ReportMenu`) + Staff (`Employee*`) | Generic `LRUCache`, 0/1 Knapsack DP (`LoadPlanner`), Luhn (`WaybillGenerator`), Merge Sort, `ParcelDAO` |

## Files everyone must know


| File | Why |
|---|---|
| `Main.java` | How the program starts (database, data loading, login, background threads), the main menu `switch`, the lists that hold all data, the `find...` and `read...` helper methods |
| `Parcel.java` | The main class of the project: its fields, the two constructors (new booking / loaded from database), how `setStatus` saves history, sends an SMS and writes to MySQL, and why it is `synchronized` |

## Member 1: Vishavjeet Singh Chauhan (Roll No: 2510992871)

**Part:** People, places, routing, security and database setup 

| File | What it does |
|---|---|
| `Main.java` | Program start, main menu `switch`, shared lists, helper methods |
| `Customer.java`, `CustomerMenu.java` | Add (with checks), view, search by name, a customer's parcels |
| `CustomerDAO.java` | Save and load customers with `PreparedStatement` |
| `SmartSearch.java` | **Levenshtein distance (2D DP)**: "prya" still finds Priya Verma |
| `Facility.java`, `FacilityMenu.java` | Add facility, parcels and employees at a facility |
| `RoadNetwork.java` | Roads between facilities and their hours (`HashMap` graph) |
| `RouteFinder.java` | **Dijkstra's algorithm** (`PriorityQueue`): fastest road route |
| `RouteMenu.java` | Find a route, view, add, change or close roads |
| `Login.java` | Username and password check with 3 tries, roles (admin / staff), change password |
| `PasswordHasher.java` | **Salted SHA-256**: passwords are stored only as salted hashes |
| `Validator.java` | Phone, name and vehicle number checks with `Character` methods |
| `DBConnection.java` | Reads `db.properties`, connects to MySQL, falls back to OFFLINE mode |
| `DatabaseSetup.java` | Creates all 7 SQL tables with foreign keys |
| `DataLoader.java` | First run: saves sample data. Later runs: loads everything back |
| `MasterDataDAO.java` | Facilities, employees, vehicles and users in MySQL |

**Topics:** classes and objects, encapsulation, `ArrayList`, `HashMap`, graph algorithms (Dijkstra & `PriorityQueue`), string & character methods, JDBC (`DriverManager`, `Connection`, `Statement`, `PreparedStatement`, `ResultSet`), SQL foreign keys, `Properties`, `MessageDigest` & `SecureRandom`, 2D-array dynamic programming (Levenshtein)

## Member 2

**Part:** Moving the parcel, background monitoring and after-delivery service 

| File | What it does |
|---|---|
| `Parcel.java` | The parcel object, `synchronized` status transitions, history and delayed check |
| `Vehicle.java`, `VehicleMenu.java` | Add vehicles, current load, maintenance, parcels on a vehicle |
| `DeliveryPlanner.java` | **Nearest neighbour**: stop order for a vehicle's deliveries |
| `TrackingMenu.java` | Track, dispatch (capacity check), arrived, out for delivery, delivered, returned |
| `TrackingEvent.java` | One step of the journey, `Comparable` so steps sort by time |
| `TrackingEventDAO.java` | Every tracking step saved as a row in MySQL |
| `VanSimulator.java` | **One thread per dispatched parcel**: drives the van and marks it `ARRIVED` |
| `DelayMonitorThread.java` | **Daemon thread**: checks for late parcels every 30 seconds and sends one "sorry" SMS |
| `AutoBackupThread.java` | **Daemon thread**: saves `backup.txt` every 5 minutes and at logout |
| `Notification.java`, `NotificationQueue.java`, `NotificationWorker.java` | **Producer–consumer** with `wait()` / `notifyAll()`: SMS messages queued by menus and sent by a background thread |
| `Complaint.java`, `ComplaintMenu.java` | Register, view, resolve complaints |
| `Feedback.java`, `FeedbackMenu.java` | Star rating after delivery, average rating |
| `Dashboard.java` | Summary screen after login, recent activity, background job counts |
| `AuditLog.java` | Who did what and when, written to `audit.log` (`synchronized` file writing) |

**Topics:** `if-else` checks, loops over `ArrayList`, status flow, `LocalDateTime`, `boolean` flags, `Comparable` & `Collections.sort`, `Thread`, `sleep`, daemon threads, `wait()` / `notifyAll()` producer–consumer, `synchronized` methods/blocks, JDBC `PreparedStatement`

## Member 3

**Part:** Money, booking, staff, caching, optimization and reports 

| File | What it does |
|---|---|
| `ParcelMenu.java` | Booking (with route & coupon), price quote, cancel with refund |
| `ParcelDAO.java` | Save a new parcel, update status and payment, load all parcels (`PreparedStatement`) |
| `WaybillGenerator.java` | **Luhn check digit** on waybill numbers (`WB10017`), catches typing mistakes |
| `PriceCalculator.java` | Rate per kg, 1 kg minimum, other city charge, insurance, 18% GST, delivery days |
| `Coupon.java` | Discount codes (`FEST10`, `FIRST20`) with a max discount and limited uses |
| `PaymentMenu.java`, `Invoice.java` | View payments, collect pending money, coupons, print invoice |
| `Employee.java`, `EmployeeMenu.java` | Add, view, transfer, remove employees |
| `ReportMenu.java` | Summary, delayed parcels, customer-wise report, income by service, **merge sort** top parcels, cache stats, SMS log, save to file |
| `LRUCache.java` | Generic **LRU cache** (`LRUCache<K, V>`): keeps recently used items, counts hits and misses |
| `RouteCache.java`, `ParcelCache.java` | Remember worked-out routes and recently tracked parcels |
| `LoadPlanner.java` | **0/1 knapsack (dynamic programming)**: most valuable load that fits in a van |

**Topics:** `static final` constants, arithmetic & `printf` formatting, `LocalDate`, `FileWriter` & `IOException`, generics (`LRUCache<K, V>`), `HashMap`, 0/1 knapsack dynamic programming, recursion (merge sort), Luhn check digit

## The parcel journey (any member can be asked)

1. **Book:** price = weight × rate + other city charge + insurance, then 18% GST, minus any coupon. The parcel gets a waybill like `WB10017` (the last digit is a check digit), status `BOOKED`, an expected date, and the road route.
2. **Dispatch** on a vehicle that has space (or let the load planner choose): status `IN_TRANSIT`. A van thread starts driving.
3. **Arrived:** the van thread marks it when the trip time is over, or staff mark it by hand. Only one of them can win.
4. **Out for delivery** with an agent of that facility: status `OUT_FOR_DELIVERY`.
5. **Delivered** (cash collected first if unpaid), or **Returned** if delivery failed.
6. Every step is saved in MySQL, written to the audit log, and sent to the receiver as an SMS. Feedback and complaints can follow.
