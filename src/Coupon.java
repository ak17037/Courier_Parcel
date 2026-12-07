// a discount code the customer can use while booking, e.g. FEST10 = 10% off
public class Coupon {
    private String code;
    private int percent;
    private double maxDiscount;   // discount can never be more than this
    private int usesLeft;

    public Coupon(String code, int percent, double maxDiscount, int usesLeft) {
        this.code = code.toUpperCase();
        this.percent = percent;
        this.maxDiscount = maxDiscount;
        this.usesLeft = usesLeft;
    }

    public double discountOn(double amount) {
        double discount = amount * percent / 100;
        if (discount > maxDiscount) discount = maxDiscount;
        return discount;
    }

    public void use() { usesLeft--; }

    public String getCode() { return code; }
    public int getPercent() { return percent; }
    public double getMaxDiscount() { return maxDiscount; }
    public int getUsesLeft() { return usesLeft; }

    // asks for a code while booking, returns null if skipped or not valid
    static Coupon askCode() {
        String code = Main.readText("Coupon code (press Enter to skip): ");
        if (code.isEmpty()) return null;
        for (Coupon c : Main.coupons) {
            if (c.getCode().equalsIgnoreCase(code)) {
                if (c.getUsesLeft() > 0) return c;
                System.out.println("This coupon has been used up.");
                return null;
            }
        }
        System.out.println("Invalid coupon code.");
        return null;
    }

    static void viewAll() {
        System.out.println("\nCode       Discount  Max (Rs)  Uses left");
        for (Coupon c : Main.coupons) {
            System.out.printf("%-10s %-9s %-9.0f %d%n", c.getCode(), c.getPercent() + "%", c.getMaxDiscount(), c.getUsesLeft());
        }
    }

    // only the admin can make new coupons
    static void addCoupon() {
        if (!Login.isAdmin()) {
            System.out.println("Only admin can add coupons.");
            return;
        }
        String code = Main.readText("Coupon code    : ").toUpperCase();
        if (code.isEmpty() || code.contains(" ")) {
            System.out.println("Code cannot be empty or have spaces.");
            return;
        }
        for (Coupon c : Main.coupons) {
            if (c.getCode().equals(code)) {
                System.out.println("This code already exists.");
                return;
            }
        }
        int percent = Main.readInt("Discount %     : ");
        if (percent < 1 || percent > 50) {
            System.out.println("Discount must be between 1% and 50%.");
            return;
        }
        double max = Main.readDouble("Max discount Rs: ");
        int uses = Main.readInt("How many uses  : ");
        if (max <= 0 || uses <= 0) {
            System.out.println("Max discount and uses must be more than 0.");
            return;
        }
        Main.coupons.add(new Coupon(code, percent, max, uses));
        AuditLog.write("Added coupon " + code + " (" + percent + "% off)");
        System.out.println("Coupon " + code + " added.");
    }
}
