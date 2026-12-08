// remembers the last few parcels that were looked up, so they are found
// without searching the whole parcel list (later: without asking the database)
public class ParcelCache {

    static LRUCache<String, Parcel> cache = new LRUCache<>(5);

    static Parcel find(String waybill) {
        String key = waybill.toUpperCase();
        if (!WaybillGenerator.isValid(key)) {
            System.out.println(key + " is not a valid waybill number (check digit does not match, maybe a typing mistake).");
            return null;
        }
        Parcel p = cache.get(key);
        if (p != null) return p;      // found in the cache

        p = Main.findParcel(key);     // not in the cache, search the list
        if (p != null) cache.put(key, p);
        return p;
    }
}
