import java.util.ArrayList;
import java.util.HashMap;

// finds the fastest road route between two facilities using Dijkstra's algorithm
public class RouteFinder {

    // returns the facility IDs on the route in order, or an empty list if there is no route
    static ArrayList<Integer> findRoute(RoadNetwork net, int start, int end) {
        ArrayList<Integer> route = new ArrayList<>();
        if (start == end) {
            route.add(start);
            return route;
        }
        if (!net.getPlaces().contains(start) || !net.getPlaces().contains(end)) return route;

        HashMap<Integer, Integer> time = new HashMap<>();      // fastest time found so far to each place
        HashMap<Integer, Integer> cameFrom = new HashMap<>();  // the place we came from on that fastest way
        ArrayList<Integer> done = new ArrayList<>();           // places whose fastest time is final
        for (int place : net.getPlaces()) {
            time.put(place, Integer.MAX_VALUE);
        }
        time.put(start, 0);

        while (true) {
            // step 1: pick the place with the smallest time that is not done yet
            int current = -1;
            int best = Integer.MAX_VALUE;
            for (int place : time.keySet()) {
                if (!done.contains(place) && time.get(place) < best) {
                    best = time.get(place);
                    current = place;
                }
            }
            if (current == -1) break;     // no more places can be reached
            if (current == end) break;    // reached the end, its time is final
            done.add(current);

            // step 2: check if going through 'current' is faster for its neighbours
            HashMap<Integer, Integer> neighbours = net.getNeighbours(current);
            for (int next : neighbours.keySet()) {
                int newTime = best + neighbours.get(next);
                if (newTime < time.get(next)) {
                    time.put(next, newTime);
                    cameFrom.put(next, current);
                }
            }
        }

        if (time.get(end) == Integer.MAX_VALUE) return route;   // end could not be reached

        // step 3: walk back from the end to the start to build the route
        int place = end;
        route.add(place);
        while (place != start) {
            place = cameFrom.get(place);
            route.add(0, place);
        }
        return route;
    }

    static int totalHours(RoadNetwork net, ArrayList<Integer> route) {
        int hours = 0;
        for (int i = 0; i + 1 < route.size(); i++) {
            hours = hours + net.getHours(route.get(i), route.get(i + 1));
        }
        return hours;
    }

    // e.g. "Sector 17 Branch -> Chandigarh Hub -> Ludhiana Branch (3 hours)"
    static String describe(ArrayList<Integer> route) {
        if (route.isEmpty()) return "No road route found";
        if (route.size() == 1) return "Same facility, no travel needed";
        String text = "";
        for (int i = 0; i < route.size(); i++) {
            if (i > 0) text = text + " -> ";
            text = text + Main.findFacility(route.get(i)).getName();
        }
        int hours = totalHours(Main.network, route);
        if (hours == 1) return text + " (1 hour)";
        return text + " (" + hours + " hours)";
    }
}
