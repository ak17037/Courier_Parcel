import java.util.HashMap;
import java.util.Set;

// the roads between our facilities and how many hours each road takes
public class RoadNetwork {

    // facility ID -> (neighbour facility ID -> hours to get there)
    private HashMap<Integer, HashMap<Integer, Integer>> roads = new HashMap<>();

    // a road can be used in both directions
    public void addRoad(int a, int b, int hours) {
        if (!roads.containsKey(a)) roads.put(a, new HashMap<>());
        if (!roads.containsKey(b)) roads.put(b, new HashMap<>());
        roads.get(a).put(b, hours);
        roads.get(b).put(a, hours);
    }

    public boolean removeRoad(int a, int b) {
        if (!hasRoad(a, b)) return false;
        roads.get(a).remove(b);
        roads.get(b).remove(a);
        return true;
    }

    public boolean hasRoad(int a, int b) {
        return roads.containsKey(a) && roads.get(a).containsKey(b);
    }

    public int getHours(int a, int b) {
        return roads.get(a).get(b);
    }

    // all facilities you can reach directly from this one
    public HashMap<Integer, Integer> getNeighbours(int id) {
        if (!roads.containsKey(id)) return new HashMap<>();
        return roads.get(id);
    }

    public Set<Integer> getPlaces() {
        return roads.keySet();
    }

    public void printAll() {
        System.out.println("\nRoad                                        Hours");
        int count = 0;
        for (int a : roads.keySet()) {
            for (int b : roads.get(a).keySet()) {
                if (a > b) continue;   // each road is saved twice (a-b and b-a), print it once
                String road = Main.findFacility(a).getName() + " <-> " + Main.findFacility(b).getName();
                System.out.printf("%-43s %d%n", road, roads.get(a).get(b));
                count++;
            }
        }
        if (count == 0) System.out.println("No roads added yet.");
    }
}
