package studio.strategy;

/** ConcreteStrategy: a flat student discount. */
public class StudentPricing implements PricingStrategy {
    private static final int PERCENT_OFF = 30;

    @Override
    public String label() { return "student"; }

    @Override
    public int totalCents(int subtotalCents, int serviceCount) {
        return subtotalCents - subtotalCents * PERCENT_OFF / 100;
    }
}
