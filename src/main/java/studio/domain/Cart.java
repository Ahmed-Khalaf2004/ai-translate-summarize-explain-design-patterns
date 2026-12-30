package studio.domain;

import java.util.ArrayList;
import java.util.List;
import studio.service.AiService;
import studio.strategy.PricingStrategy;
import studio.strategy.StandardPricing;

/** Context of the Strategy pattern: it knows that a price can be calculated, not how. */
public class Cart {
    private final List<OrderLine> lines = new ArrayList<>();
    private PricingStrategy pricing = new StandardPricing();

    public void add(AiService service, String input) { lines.add(new OrderLine(service, input)); }

    /** Can be called at any time before the order is placed; the new total applies immediately. */
    public void setPricingStrategy(PricingStrategy pricing) { this.pricing = pricing; }

    public String pricingLabel() { return pricing.label(); }

    public int subtotalCents() {
        int sum = 0;
        for (OrderLine line : lines) sum += line.service().priceCents();
        return sum;
    }

    public int totalCents() { return pricing.totalCents(subtotalCents(), lines.size()); }

    public boolean isEmpty() { return lines.isEmpty(); }

    public List<OrderLine> lines() { return List.copyOf(lines); }
}
