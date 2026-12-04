package ca.uregina.library.model;

/** Converts between cents and dollar text such as "$4.75". */
public final class Money {

    private Money() {
    }

    /** Formats cents as dollars, for example 475 becomes "$4.75". */
    public static String format(long cents) {
        return String.format("$%d.%02d", cents / 100, cents % 100);
    }

    /**
     * Parses a dollar amount such as "4.75" or "$4.75" into cents.
     *
     * @throws IllegalArgumentException if the text is not a valid amount with at most 2 decimals
     */
    public static long parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Amount must not be empty");
        }
        String t = text.trim().replace("$", "");
        if (!t.matches("\\d+(\\.\\d{1,2})?")) {
            throw new IllegalArgumentException("Amount must be a number like 4.75");
        }
        String[] parts = t.split("\\.");
        long dollars = Long.parseLong(parts[0]);
        long cents = 0;
        if (parts.length == 2) {
            cents = Long.parseLong(parts[1].length() == 1 ? parts[1] + "0" : parts[1]);
        }
        return dollars * 100 + cents;
    }
}
