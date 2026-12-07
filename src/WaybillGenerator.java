// makes waybill numbers with a check digit at the end (Luhn algorithm, same as credit cards)
// e.g. 1001 -> "WB10017". If someone types one digit wrong, the check digit will not match.
public class WaybillGenerator {

    static String make(int number) {
        String digits = String.valueOf(number);
        return "WB" + digits + checkDigit(digits);
    }

    // Luhn: from the right, double every second digit (if it becomes more than 9, subtract 9),
    // add everything up, and choose the digit that makes the total end in 0
    static int checkDigit(String digits) {
        int sum = 0;
        boolean doubleIt = true;   // the digit right next to the check digit is doubled
        for (int i = digits.length() - 1; i >= 0; i--) {
            int d = digits.charAt(i) - '0';
            if (doubleIt) {
                d = d * 2;
                if (d > 9) d = d - 9;
            }
            sum = sum + d;
            doubleIt = !doubleIt;
        }
        return (10 - sum % 10) % 10;
    }

    static boolean isValid(String waybill) {
        String w = waybill.toUpperCase();
        if (!w.startsWith("WB") || w.length() < 4) return false;
        String digits = w.substring(2);
        for (int i = 0; i < digits.length(); i++) {
            if (!Character.isDigit(digits.charAt(i))) return false;
        }
        String body = digits.substring(0, digits.length() - 1);
        int lastDigit = digits.charAt(digits.length() - 1) - '0';
        return checkDigit(body) == lastDigit;
    }

    // "WB10017" -> 1001 (the number without the check digit)
    static int numberPart(String waybill) {
        return Integer.parseInt(waybill.substring(2, waybill.length() - 1));
    }
}
