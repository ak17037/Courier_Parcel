import java.sql.SQLException;

// fills the lists in Main at start: from MySQL if it is connected, otherwise from the sample data
public class DataLoader {

    static void load() {
        Main.loadCouponsAndRoads();   // these are always set in the code

        if (DBConnection.isOnline()) {
            try {
                loadFromDatabase();
                return;
            } catch (SQLException e) {
                System.out.println("[DB] Could not load data (" + e.getMessage() + "). Working OFFLINE.");
                DBConnection.goOffline();
                clearAll();
            }
        }
        Main.loadSampleData();
        Login.addDefaultUsers();
    }

    static void loadFromDatabase() throws SQLException {
        DatabaseSetup.createTables();
        Main.facilities.addAll(MasterDataDAO.loadFacilities());

        if (Main.facilities.isEmpty()) {
            // first run: tables are empty, so save the sample data into them
            Main.loadSampleData();
            for (Facility f : Main.facilities) MasterDataDAO.saveFacility(f);
            for (Customer c : Main.customers) CustomerDAO.save(c);
            for (Employee e : Main.employees) MasterDataDAO.saveEmployee(e);
            for (Vehicle v : Main.vehicles) MasterDataDAO.saveVehicle(v);
            Login.addDefaultUsers();   // also saves them with hashed passwords
            System.out.println("[DB] First run: tables created and sample data saved.");
            return;
        }

        // order matters: employees need facilities, parcels need customers and facilities
        Main.customers.addAll(CustomerDAO.loadAll());
        Main.employees.addAll(MasterDataDAO.loadEmployees());
        Main.vehicles.addAll(MasterDataDAO.loadVehicles());
        MasterDataDAO.loadUsers();
        if (Login.userCount() == 0) Login.addDefaultUsers();
        Main.parcels.addAll(ParcelDAO.loadAll());
        TrackingEventDAO.loadIntoParcels();

        // next waybill number continues after the biggest one saved
        for (Parcel p : Main.parcels) {
            int number = WaybillGenerator.numberPart(p.getWaybill());   // "WB10017" -> 1001
            if (number >= ParcelMenu.nextWaybill) ParcelMenu.nextWaybill = number + 1;
        }
        System.out.println("[DB] Loaded " + Main.customers.size() + " customers and " + Main.parcels.size() + " parcels.");
    }

    // if loading stopped half way, throw away what was loaded and start clean
    static void clearAll() {
        Main.customers.clear();
        Main.facilities.clear();
        Main.employees.clear();
        Main.vehicles.clear();
        Main.parcels.clear();
        Login.clearUsers();
    }
}
