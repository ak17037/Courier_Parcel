import java.util.ArrayList;

// a van carrying parcels for many facilities: in which order should it visit them?
// nearest neighbour: from where you are, always drive to the closest stop not visited yet
public class DeliveryPlanner {

    static void planForVehicle() {
        Vehicle v = Main.findVehicle(Main.readText("Vehicle number: "));
        if (v == null) {
            System.out.println("Vehicle not found.");
            return;
        }

        // the facilities this van must visit, and where it starts from
        ArrayList<Integer> stops = new ArrayList<>();
        int start = -1;
        for (Parcel p : Main.parcels) {
            if (p.getStatus().equals("IN_TRANSIT") && v.getNumber().equals(p.getVehicleNumber())) {
                if (start == -1) start = p.getFrom().getId();
                int stop = p.getTo().getId();
                if (!stops.contains(stop)) stops.add(stop);
            }
        }
        if (stops.isEmpty()) {
            System.out.println("Vehicle " + v.getNumber() + " is not carrying any parcels.");
            return;
        }

        System.out.println("\nStop order for " + v.getNumber() + ", starting at " + Main.findFacility(start).getName() + ":");
        int current = start;
        int totalHours = 0;
        int stopNumber = 1;
        while (!stops.isEmpty()) {
            // find the closest stop from where the van is now
            int nearest = -1;
            int nearestHours = Integer.MAX_VALUE;
            for (int stop : stops) {
                ArrayList<Integer> route = RouteCache.getRoute(current, stop);
                if (route.isEmpty()) continue;   // no road to this stop
                int hours = RouteFinder.totalHours(Main.network, route);
                if (hours < nearestHours) {
                    nearestHours = hours;
                    nearest = stop;
                }
            }
            if (nearest == -1) break;   // the rest cannot be reached by road

            totalHours = totalHours + nearestHours;
            System.out.printf("  %d. %-20s +%d h  (total %d h)  %s%n", stopNumber, Main.findFacility(nearest).getName(),
                    nearestHours, totalHours, waybillsFor(v, nearest));
            stops.remove(Integer.valueOf(nearest));   // remove the value, not the position
            current = nearest;
            stopNumber++;
        }
        for (int stop : stops) {
            System.out.println("  No road to " + Main.findFacility(stop).getName() + ", plan this stop by hand.");
        }
    }

    // the waybills this van drops at one facility, e.g. "[WB10017, WB10025]"
    static String waybillsFor(Vehicle v, int facilityId) {
        ArrayList<String> list = new ArrayList<>();
        for (Parcel p : Main.parcels) {
            if (p.getStatus().equals("IN_TRANSIT") && v.getNumber().equals(p.getVehicleNumber())
                    && p.getTo().getId() == facilityId) {
                list.add(p.getWaybill());
            }
        }
        return list.toString();
    }
}
