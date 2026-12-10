import java.util.ArrayList;

// chooses which waiting parcels to put in a van so the load is worth the most money
// without going over the van's free space (0/1 knapsack, dynamic programming)
public class LoadPlanner {

    static ArrayList<Parcel> bestLoad(ArrayList<Parcel> waiting, int freeKg) {
        int n = waiting.size();
        int[] kg = new int[n];
        for (int i = 0; i < n; i++) {
            kg[i] = (int) Math.ceil(waiting.get(i).getWeight());   // round up, so we never overload
        }

        // best[i][w] = most money we can carry using the first i parcels and w kg of space
        double[][] best = new double[n + 1][freeKg + 1];
        for (int i = 1; i <= n; i++) {
            double value = waiting.get(i - 1).getAmount();
            for (int w = 0; w <= freeKg; w++) {
                best[i][w] = best[i - 1][w];                        // choice 1: leave parcel i
                if (kg[i - 1] <= w) {                               // choice 2: take parcel i, if it fits
                    double take = best[i - 1][w - kg[i - 1]] + value;
                    if (take > best[i][w]) best[i][w] = take;
                }
            }
        }

        // walk back through the table to see which parcels were taken
        ArrayList<Parcel> chosen = new ArrayList<>();
        int w = freeKg;
        for (int i = n; i >= 1; i--) {
            if (best[i][w] != best[i - 1][w]) {
                chosen.add(0, waiting.get(i - 1));
                w = w - kg[i - 1];
            }
        }
        return chosen;
    }

    static void planForVehicle() {
        VehicleMenu.viewAll();
        Vehicle v = Main.findVehicle(Main.readText("Vehicle number: "));
        if (v == null || !v.getStatus().equals("Available")) {
            System.out.println("Choose an available vehicle from the list.");
            return;
        }
        FacilityMenu.viewAll();
        Facility f = Main.findFacility(Main.readInt("Loading at facility ID: "));
        if (f == null) {
            System.out.println("Facility not found.");
            return;
        }

        ArrayList<Parcel> waiting = new ArrayList<>();
        for (Parcel p : Main.parcels) {
            if (p.getStatus().equals("BOOKED") && p.getFrom() == f) waiting.add(p);
        }
        if (waiting.isEmpty()) {
            System.out.println("No booked parcels waiting at " + f.getName() + ".");
            return;
        }
        int freeKg = (int) (v.getCapacity() - VehicleMenu.currentLoad(v));
        ArrayList<Parcel> chosen = bestLoad(waiting, freeKg);
        if (chosen.isEmpty()) {
            System.out.println("None of the " + waiting.size() + " waiting parcels fits in the free space (" + freeKg + " kg).");
            return;
        }

        double kg = 0;
        double money = 0;
        System.out.println("\nBest load for " + v.getNumber() + " (" + freeKg + " kg free):");
        for (Parcel p : chosen) {
            System.out.printf("  %-9s %7.1f kg  Rs %10.2f  to %s%n", p.getWaybill(), p.getWeight(), p.getAmount(), p.getTo().getName());
            kg = kg + p.getWeight();
            money = money + p.getAmount();
        }
        System.out.printf("Total: %.1f kg, Rs %.2f. Left behind: %d parcel(s).%n", kg, money, waiting.size() - chosen.size());

        if (Main.readYesNo("Dispatch these parcels now?")) {
            for (Parcel p : chosen) {
                TrackingMenu.dispatchParcel(p, v);
            }
        }
    }
}
