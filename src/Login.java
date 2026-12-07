import java.util.ArrayList;

public class Login {

    // one entry per user (same position in every list); passwords are kept only as salted hashes
    static ArrayList<String> usernames = new ArrayList<>();
    static ArrayList<String> salts = new ArrayList<>();
    static ArrayList<String> hashes = new ArrayList<>();
    static ArrayList<String> roles = new ArrayList<>();

    static String currentUser;
    static String currentRole;

    static void addUser(String username, String salt, String hash, String role) {
        usernames.add(username);
        salts.add(salt);
        hashes.add(hash);
        roles.add(role);
    }

    // starting users, used offline or on the first run with an empty database
    static void addDefaultUsers() {
        createUser("admin", "admin123", "admin");
        createUser("staff", "staff123", "staff");
    }

    static void createUser(String username, String password, String role) {
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash(password, salt);
        addUser(username, salt, hash, role);
        MasterDataDAO.saveUser(username, salt, hash, role);
    }

    static int userCount() { return usernames.size(); }

    static void clearUsers() {
        usernames.clear();
        salts.clear();
        hashes.clear();
        roles.clear();
    }

    // gives 3 chances to enter the right username and password
    static boolean login() {
        System.out.println("Please login to continue.");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String user = Main.readText("Username: ");
            String pass = Main.readText("Password: ");

            int i = usernames.indexOf(user);
            if (i != -1 && PasswordHasher.matches(pass, salts.get(i), hashes.get(i))) {
                currentUser = user;
                currentRole = roles.get(i);
                AuditLog.write("Logged in");
                System.out.println("Login successful. Welcome, " + user + "!");
                return true;
            }
            AuditLog.write("Failed login for username '" + user + "'");
            System.out.println("Wrong username or password. Tries left: " + (3 - attempt));
        }
        return false;
    }

    static boolean isAdmin() {
        return "admin".equals(currentRole);
    }

    // a new salt is made every time, so the old hash is useless after a change
    static void changePassword() {
        int i = usernames.indexOf(currentUser);
        String oldPass = Main.readText("Current password : ");
        if (!PasswordHasher.matches(oldPass, salts.get(i), hashes.get(i))) {
            System.out.println("Current password is wrong.");
            return;
        }
        String newPass = Main.readText("New password     : ");
        if (newPass.length() < 6) {
            System.out.println("Password must have at least 6 characters.");
            return;
        }
        if (!newPass.equals(Main.readText("Type it again    : "))) {
            System.out.println("Passwords do not match.");
            return;
        }
        String salt = PasswordHasher.newSalt();
        String hash = PasswordHasher.hash(newPass, salt);
        salts.set(i, salt);
        hashes.set(i, hash);
        MasterDataDAO.saveUser(currentUser, salt, hash, currentRole);
        AuditLog.write("Changed own password");
        System.out.println("Password changed.");
    }
}
