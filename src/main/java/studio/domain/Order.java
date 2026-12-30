package studio.domain;

import java.util.List;

public class Order {
    private final int id;
    private final Customer customer;
    private final List<OrderLine> lines;
    private final int totalCents;
    private OrderStatus status = OrderStatus.CREATED;

    public Order(int id, Customer customer, List<OrderLine> lines, int totalCents) {
        this.id = id;
        this.customer = customer;
        this.lines = List.copyOf(lines);
        this.totalCents = totalCents;
    }

    public void moveTo(OrderStatus next) {
        if (!status.canMoveTo(next)) {
            throw new IllegalStateException("Order #" + id + " cannot go from " + status + " to " + next);
        }
        status = next;
    }

    public int id() { return id; }

    public Customer customer() { return customer; }

    public List<OrderLine> lines() { return lines; }

    public int totalCents() { return totalCents; }

    public OrderStatus status() { return status; }
}
