package studio.strategy;

/** ConcreteStrategy. Having a "no discount" object saves the cart from checking for null. */
public class StandardPricing implements PricingStrategy {
    @Override
    public String label() { return "standard"; }

    @Override
    public int totalCents(int subtotalCents, int serviceCount) { return subtotalCents; }
}
