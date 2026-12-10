import java.util.ArrayList;

// finds customers even when the name is typed with small mistakes ("Prya" finds "Priya Verma")
// uses Levenshtein distance = how many letters must be added, removed or changed to turn one word into the other
public class SmartSearch {

    static int distance(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) d[i][0] = i;   // remove all letters of a
        for (int j = 0; j <= b.length(); j++) d[0][j] = j;   // add all letters of b

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int change = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                int remove = d[i - 1][j] + 1;
                int add = d[i][j - 1] + 1;
                int replace = d[i - 1][j - 1] + change;
                d[i][j] = Math.min(remove, Math.min(add, replace));
            }
        }
        return d[a.length()][b.length()];
    }

    // smallest distance between the search text and the full name or any single word of it
    static int nameDistance(String search, String name) {
        int best = distance(search, name);
        for (String word : name.split(" ")) {
            int d = distance(search, word);
            if (d < best) best = d;
        }
        return best;
    }

    // customers within 2 mistakes, closest first
    static ArrayList<Customer> similarCustomers(String search) {
        ArrayList<Customer> result = new ArrayList<>();
        for (int mistakes = 1; mistakes <= 2; mistakes++) {
            for (Customer c : Main.customers) {
                if (nameDistance(search, c.getName().toLowerCase()) == mistakes) result.add(c);
            }
        }
        return result;
    }
}
