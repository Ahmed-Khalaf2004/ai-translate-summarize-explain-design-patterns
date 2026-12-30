package studio.app;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import studio.domain.Cart;
import studio.domain.Customer;
import studio.domain.Order;
import studio.domain.OrderLine;
import studio.domain.OrderStatus;
import studio.observer.OrderObserver;

/** Moves an order through its life: placed, paid, run, delivered. */
public class OrderDesk {
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private final List<OrderObserver> followers;
    private int lastId = 0;

    /** The followers hear about every order this desk places. */
    public OrderDesk(List<OrderObserver> followers) { this.followers = List.copyOf(followers); }

    public Order placeAndPay(Customer customer, Cart cart) {
        if (cart.isEmpty()) throw new IllegalArgumentException("The cart is empty");
        Order order = new Order(++lastId, customer, cart.lines(), cart.totalCents());
        followers.forEach(order::registerObserver);
        orders.put(order.id(), order);
        order.moveTo(customer.charge(order.totalCents()) ? OrderStatus.PAID : OrderStatus.CANCELLED);
        return order;
    }

    /** Runs the oldest paid order and returns one result per line, or nothing when the queue is empty. */
    public Optional<List<String>> runNext() {
        for (Order order : orders.values()) {
            if (order.status() == OrderStatus.PAID) return Optional.of(run(order));
        }
        return Optional.empty();
    }

    private List<String> run(Order order) {
        order.moveTo(OrderStatus.RUNNING);
        List<String> results = new ArrayList<>();
        try {
            for (OrderLine line : order.lines()) results.add(line.service().run(line.input()));
            order.moveTo(OrderStatus.DELIVERED);
        } catch (IllegalArgumentException badInput) {
            // A failed order is not billed, and half-finished results are not handed over.
            order.customer().refund(order.totalCents());
            order.moveTo(OrderStatus.FAILED);
            results = List.of("Failed: " + badInput.getMessage());
        }
        return results;
    }

    public void cancel(int orderId) {
        Order order = find(orderId);
        boolean wasPaid = order.status() == OrderStatus.PAID;
        order.moveTo(OrderStatus.CANCELLED);
        if (wasPaid) order.customer().refund(order.totalCents());
    }

    public Order find(int orderId) {
        Order order = orders.get(orderId);
        if (order == null) throw new IllegalArgumentException("No order #" + orderId);
        return order;
    }
}
