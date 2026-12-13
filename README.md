# Courier & Parcel Management System

**Course:** 25CSE0202 – Programming in Java
**Institution:** Chitkara University
**Evaluation:** CE-1

A terminal program for a courier company, written in simple Java (50 classes). Staff log in, add customers, book parcels, send them on vans, track them, deliver them, collect payment, handle complaints and feedback, and see reports.

- **MySQL with JDBC:** all data is saved and loaded back. If MySQL is not running, the program still works **offline** with sample data.
- **Multithreading:** SMS alerts, van trips, delay checks and auto backup run in the background.
- **Algorithms:** Dijkstra routes, LRU cache, Luhn check digit, 0/1 knapsack, nearest neighbour, Levenshtein search, merge sort, salted SHA-256 passwords.

## How to run

You need JDK 11 or newer.

```cmd
scripts\compile.bat
scripts\run.bat
```

Or by hand:

```cmd
javac -d out src\*.java
java -cp "out;lib\*" Main
```

**Login:** `admin` / `admin123` (can do everything) or `staff` / `staff123`. You get 3 tries. Passwords can be changed from main menu option 13.

### Connecting to MySQL (optional)

Without these steps the program runs offline and nothing is saved.

1. Put the MySQL JDBC driver in `lib\`: `mysql-connector-j-9.7.0.jar` from Maven Central (`https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.7.0/`).
2. Start MySQL (on Windows, the `MySQL80` service).
3. Copy `db.properties.example` to `db.properties` and write your MySQL user and password in it. Git ignores `db.properties`, so the password is never pushed.
4. Run the program. On the first run it creates the database `courier_db`, makes 7 tables and saves the sample data. After that, everything is loaded from MySQL.

## Files (50)

### Data classes

| File | What it stores |
|---|---|
| `Customer.java` | ID, name, phone, city |
| `Facility.java` | A hub or branch office: ID, name, city |
| `Employee.java` | ID, name, role, phone, facility |
| `Vehicle.java` | Number, model, capacity in kg, status (Available / Maintenance) |
| `Parcel.java` | Sender, receiver, route, weight, price, coupon, payment, status, dates, tracking history |
| `TrackingEvent.java` | One step of a parcel's journey: time, status, remark, who did it |
| `Complaint.java` | A problem with a parcel and the reply given |
| `Feedback.java` | 1 to 5 star rating and comment |
| `Coupon.java` | Discount code: percent, max discount, uses left |
| `Notification.java` | One SMS message: phone, text, time |

### Menu classes

| File | What you can do |
|---|---|
| `CustomerMenu.java` | Add, view, search customers (finds names even with typing mistakes), a customer's parcels |
| `ParcelMenu.java` | Book (with coupon and road route), price quote, view, cancel with refund |
| `TrackingMenu.java` | Track a parcel and move it through each step |
| `VehicleMenu.java` | Vehicles, load, maintenance, **best load planner**, **stop order planner** |
| `FacilityMenu.java` | Add facilities, see parcels and staff at a facility |
| `EmployeeMenu.java` | Add, view, transfer, remove employees |
| `PaymentMenu.java` | Payments, collect pending money, invoice, view and add coupons |
| `ComplaintMenu.java` | Register, view and resolve complaints |
| `FeedbackMenu.java` | Feedback after delivery, average rating |
| `RouteMenu.java` | Fastest route between facilities, view, add, change or close roads |
| `ReportMenu.java` | Summary, delayed parcels, income, save to file, audit log, cache statistics, SMS log, top parcels |
| `Dashboard.java` | Summary screen after login: today's numbers, recent activity, background jobs |

### Helper classes

| File | What it does |
|---|---|
| `Main.java` | Starts everything, main menu, keeps all the lists, search and input methods |
| `Login.java` | Login with 3 tries, admin / staff roles, change password |
| `Validator.java` | Checks phone number, name and vehicle number |
| `PriceCalculator.java` | All pricing rules and the bill |
| `Invoice.java` | Prints the invoice of a parcel |
| `AuditLog.java` | Writes who did what to `audit.log` |

### Database (JDBC + MySQL)

| File | What it does |
|---|---|
| `DBConnection.java` | Reads `db.properties`, connects, or switches to offline mode |
| `DatabaseSetup.java` | Creates the tables: users, facilities, customers, employees, vehicles, parcels, tracking_events |
| `DataLoader.java` | Loads all data at start (or saves the sample data on the first run) |
| `CustomerDAO.java` | SQL for customers |
| `ParcelDAO.java` | SQL for parcels |
| `TrackingEventDAO.java` | SQL for tracking steps |
| `MasterDataDAO.java` | SQL for facilities, employees, vehicles and users |

All SQL uses `PreparedStatement`, and every database call opens its own connection, so background threads never share one.

### Background threads

| File | What it does |
|---|---|
| `NotificationQueue.java` | Producer-consumer queue with `wait()` / `notifyAll()` |
| `NotificationWorker.java` | Sends the SMS messages one by one (to `notifications.log`) |
| `VanSimulator.java` | One thread per dispatched parcel: marks it ARRIVED after the trip (1 road hour = 2 seconds) |
| `DelayMonitorThread.java` | Every 30 seconds, sends a "sorry" SMS for each late parcel (once) |
| `AutoBackupThread.java` | Saves `backup.txt` every 5 minutes and at logout |

Background threads never print on the menu screen; the Dashboard shows their counts instead. Shared data is protected with `synchronized`, and `Parcel.changeStatus()` makes sure a van and a staff member cannot both mark the same parcel ARRIVED.

### Algorithms

| File | Algorithm | Used for |
|---|---|---|
| `RouteFinder.java` | Dijkstra | Fastest road route between two facilities |
| `RoadNetwork.java` | Graph (`HashMap`) | Roads and travel hours |
| `LRUCache.java` | Least Recently Used cache | Base for the two caches below |
| `RouteCache.java`, `ParcelCache.java` | LRU cache | Routes already worked out, recently tracked parcels |
| `WaybillGenerator.java` | Luhn check digit | `WB10017`: a mistyped waybill is caught at once |
| `LoadPlanner.java` | 0/1 knapsack (dynamic programming) | The most valuable set of parcels that fits in a van |
| `DeliveryPlanner.java` | Nearest neighbour | Order in which a van visits its stops |
| `SmartSearch.java` | Levenshtein distance | Customer search that allows small typing mistakes |
| `ReportMenu.java` | Merge sort | Top parcels by amount |
| `PasswordHasher.java` | Salted SHA-256 | Passwords are stored only as hashes |

## Price of a parcel

| Service | Rate | Delivery |
|---|---|---|
| Express | Rs 100 per kg | 1 day |
| Standard | Rs 50 per kg | 3 days |
| Economy | Rs 30 per kg | 5 days |

- Minimum charge is for 1 kg.
- Rs 50 extra if the two facilities are in different cities.
- Optional insurance: 2% of the item value.
- 18% GST is added on top.
- A coupon can then take a percentage off, up to its limit (`FEST10`: 10% up to Rs 100; `FIRST20`: 20% up to Rs 150, one use).

## A parcel's journey

```
BOOKED -> IN_TRANSIT -> ARRIVED -> OUT_FOR_DELIVERY -> DELIVERED
   |                                       |
   +-> CANCELLED (refund if paid)          +-> RETURNED (delivery failed)
```

1. **Book** (Parcels menu): choose sender, receiver, route, weight, service and an optional coupon. The road route and the expected date are shown.
2. **Dispatch** (Tracking menu, or Vehicles → best load planner): the van must have space. A van thread starts.
3. **Arrived**: set by the van thread when the trip is over, or by hand.
4. **Out for delivery**: give it to a delivery agent who works at that facility.
5. **Delivered**: cash is collected first if the payment is pending. If no one is home, mark it **Returned**.

Every status change is saved with the time and the user who made it. It is stored in MySQL, written to `audit.log` and sent to the receiver as an SMS.

## Files the program makes

| File | Made by |
|---|---|
| `audit.log` | Every action (login, booking, status change, payment, road change) |
| `notifications.log` | Every SMS sent |
| `backup.txt` | Auto backup of all parcels |
| `parcels_report.txt` | Reports → Save parcel list to a file |

All of these are ignored by git.

## Java topics used

- **OOP:** classes, objects, constructors (including `this(...)`), encapsulation, `static`, `final`, generics (`LRUCache<K, V>`), the `Comparable` interface
- **Collections:** `ArrayList`, `HashMap`, `Collections.sort`
- **Exception handling:** `NumberFormatException`, `IOException`, `SQLException`, `InterruptedException`, try-with-resources
- **File handling:** `FileWriter`, `PrintWriter`, `BufferedReader`, `Properties`
- **JDBC:** `DriverManager`, `Connection`, `Statement`, `PreparedStatement`, `ResultSet`, foreign keys
- **Multithreading:** `extends Thread`, daemon threads, `sleep`, `synchronized` methods and blocks, `wait()` / `notifyAll()`
- **Security:** `MessageDigest` (SHA-256), `SecureRandom` salts
- **Date and time:** `LocalDate`, `LocalDateTime`, `DateTimeFormatter`

The separate `CourierTrackingModule/` folder is a standalone Dijkstra tracking demo. It does not share code with this program.

See [TEAM_DIVISION.md](TEAM_DIVISION.md) for who explains which file.
