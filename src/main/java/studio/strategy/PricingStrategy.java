package studio.strategy;

/** Strategy: one way to turn a subtotal into the amount the customer pays. */
public interface PricingStrategy {
    String label();

    int totalCents(int subtotalCents, int serviceCount);
}
