import java.util.ArrayList;

// remembers routes that were already worked out, so Dijkstra does not run again for the same trip
public class RouteCache {

    static LRUCache<String, ArrayList<Integer>> cache = new LRUCache<>(10);

    static ArrayList<Integer> getRoute(int from, int to) {
        String key = from + "-" + to;
        ArrayList<Integer> route = cache.get(key);
        if (route != null) return route;

        route = RouteFinder.findRoute(Main.network, from, to);
        cache.put(key, route);
        return route;
    }

    // must be called whenever a road is added, changed or removed, because saved routes may be wrong now
    static void clear() {
        cache.clear();
    }
}
