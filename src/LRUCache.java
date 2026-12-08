import java.util.ArrayList;
import java.util.HashMap;

// a small, fast memory that keeps only a few items
// when it is full, the item that was not used for the longest time is thrown out
// (LRU = Least Recently Used)
public class LRUCache<K, V> {
    private int capacity;
    private HashMap<K, V> items = new HashMap<>();
    private ArrayList<K> order = new ArrayList<>();   // first = used longest ago, last = used most recently
    private int hits;
    private int misses;
    private int thrownOut;

    public LRUCache(int capacity) {
        this.capacity = capacity;
    }

    // returns the saved value, or null if it is not in the cache
    public V get(K key) {
        if (!items.containsKey(key)) {
            misses++;
            return null;
        }
        hits++;
        order.remove(key);   // move the key to the end, it is now the most recently used
        order.add(key);
        return items.get(key);
    }

    public void put(K key, V value) {
        if (items.containsKey(key)) {
            order.remove(key);
        } else if (items.size() == capacity) {
            K oldest = order.remove(0);   // cache is full, throw out the least recently used
            items.remove(oldest);
            thrownOut++;
        }
        items.put(key, value);
        order.add(key);
    }

    public void clear() {
        items.clear();
        order.clear();
    }

    public void printStats(String name) {
        int total = hits + misses;
        double hitRate = 0;
        if (total > 0) hitRate = hits * 100.0 / total;
        System.out.println(name);
        System.out.println("  Items       : " + items.size() + " of " + capacity);
        System.out.printf("  Hits/Misses : %d / %d (hit rate %.1f%%)%n", hits, misses, hitRate);
        System.out.println("  Thrown out  : " + thrownOut);
        System.out.println("  Oldest -> newest used: " + order);
    }
}
