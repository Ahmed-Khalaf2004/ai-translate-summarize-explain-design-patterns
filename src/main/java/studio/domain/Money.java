package studio.domain;

/** Prices are whole cents because double cannot represent values such as 0.10 exactly. */
public final class Money {
    private Money() { }

    public static String format(int cents) {
        return String.format(java.util.Locale.ROOT, "$%d.%02d", cents / 100, cents % 100);
    }
}
