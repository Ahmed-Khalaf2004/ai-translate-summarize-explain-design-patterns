package studio.domain;

import java.util.ArrayList;
import java.util.List;
import studio.observer.OrderObserver;
import studio.observer.Subject;

/** ConcreteSubject: it announces its own status changes, so no caller can forget to. */
public class Order implements Subject {
    private final int id;
    private final Customer customer;
    private final List<OrderLine> lines;
    private final int totalCents;
    private final List<OrderObserver> observers = new ArrayList<>();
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
        notifyObservers();
    }

    @Override
    public void registerObserver(OrderObserver observer) {
        // Registering twice would deliver every message twice.
        if (!observers.contains(observer)) observers.add(observer);
    }

    @Override
    public void removeObserver(OrderObserver observer) { observers.remove(observer); }

    @Override
    public void notifyObservers() {
        // The copy lets an observer remove itself while it is being notified.
        for (OrderObserver observer : List.copyOf(observers)) observer.update(this);
    }

    public int id() { return id; }

    public Customer customer() { return customer; }

    public List<OrderLine> lines() { return lines; }

    public int totalCents() { return totalCents; }

    public OrderStatus status() { return status; }
}
