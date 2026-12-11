public class RouteMenu {

    static void show() {
        while (true) {
            System.out.println("\n------ ROUTES & ROADS ------");
            System.out.println("1. Find fastest route");
            System.out.println("2. View all roads");
            System.out.println("3. Add or change a road (admin)");
            System.out.println("4. Close a road (admin)");
            System.out.println("0. Back");
            int choice = Main.readInt("Enter choice: ");

            switch (choice) {
                case 1: findRoute(); break;
                case 2: Main.network.printAll(); break;
                case 3: addOrChangeRoad(); break;
                case 4: closeRoad(); break;
                case 0: return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    static void findRoute() {
        FacilityMenu.viewAll();
        Facility from = Main.findFacility(Main.readInt("From facility ID : "));
        Facility to = Main.findFacility(Main.readInt("To facility ID   : "));
        if (from == null || to == null) {
            System.out.println("Facility not found.");
            return;
        }
        System.out.println("Fastest route: " + RouteFinder.describe(RouteCache.getRoute(from.getId(), to.getId())));
    }

    static void addOrChangeRoad() {
        if (!Login.isAdmin()) {
            System.out.println("Only admin can change roads.");
            return;
        }
        FacilityMenu.viewAll();
        Facility a = Main.findFacility(Main.readInt("First facility ID  : "));
        Facility b = Main.findFacility(Main.readInt("Second facility ID : "));
        if (a == null || b == null || a == b) {
            System.out.println("Please choose two different facilities from the list.");
            return;
        }
        int hours = Main.readInt("Hours by road      : ");
        if (hours < 1) {
            System.out.println("Hours must be 1 or more.");
            return;
        }
        Main.network.addRoad(a.getId(), b.getId(), hours);
        RouteCache.clear();   // saved routes may not be the fastest any more
        AuditLog.write("Road " + a.getName() + " <-> " + b.getName() + " set to " + hours + " hours");
        System.out.println("Road saved. Routes will be worked out again.");
    }

    // e.g. a road is blocked by flood or repair work
    static void closeRoad() {
        if (!Login.isAdmin()) {
            System.out.println("Only admin can close roads.");
            return;
        }
        Facility a = Main.findFacility(Main.readInt("First facility ID  : "));
        Facility b = Main.findFacility(Main.readInt("Second facility ID : "));
        if (a == null || b == null || !Main.network.removeRoad(a.getId(), b.getId())) {
            System.out.println("There is no road between these facilities.");
            return;
        }
        RouteCache.clear();
        AuditLog.write("Road " + a.getName() + " <-> " + b.getName() + " closed");
        System.out.println("Road closed. Routes will be worked out again.");
    }
}
