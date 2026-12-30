package studio.domain;

import java.util.ArrayList;
import java.util.List;
import studio.service.AiService;

public class Cart {
    private final List<OrderLine> lines = new ArrayList<>();
    private String plan = "standard";

    public void add(AiService service, String input) { lines.add(new OrderLine(service, input)); }

    public void setPlan(String plan) { this.plan = plan; }

    public String plan() { return plan; }

    public int subtotalCents() {
        int sum = 0;
        for (OrderLine line : lines) sum += line.service().priceCents();
        return sum;
    }

    public int totalCents() {
        int subtotal = subtotalCents();
        if (plan.equals("student")) {
            return subtotal - subtotal * 30 / 100;
        } else if (plan.equals("bulk")) {
            return lines.size() >= 3 ? subtotal - subtotal * 15 / 100 : subtotal;
        } else {
            return subtotal;
        }
    }

    public boolean isEmpty() { return lines.isEmpty(); }

    public List<OrderLine> lines() { return List.copyOf(lines); }
}
