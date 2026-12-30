package studio.strategy;

/** ConcreteStrategy: rewards bigger orders. It is the reason serviceCount is part of the interface. */
public class BulkPricing implements PricingStrategy {
    private static final int MINIMUM_SERVICES = 3;
    private static final int PERCENT_OFF = 15;

    @Override
    public String label() { return "bulk"; }

    @Override
    public int totalCents(int subtotalCents, int serviceCount) {
        if (serviceCount < MINIMUM_SERVICES) return subtotalCents;
        return subtotalCents - subtotalCents * PERCENT_OFF / 100;
    }
}
