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
import studio.notification.BillingLog;
import studio.notification.CustomerInbox;
import studio.notification.OpsScreen;

/** Moves an order through its life: placed, paid, run, delivered. */
public class OrderDesk {
    private final Map<Integer, Order> orders = new LinkedHashMap<>();
    private final CustomerInbox inbox;
    private final OpsScreen opsScreen;
    private final BillingLog billingLog;
    private int lastId = 0;

    public OrderDesk(CustomerInbox inbox, OpsScreen opsScreen, BillingLog billingLog) {
        this.inbox = inbox;
        this.opsScreen = opsScreen;
        this.billingLog = billingLog;
    }

    public Order placeAndPay(Customer customer, Cart cart) {
        if (cart.isEmpty()) throw new IllegalArgumentException("The cart is empty");
        Order order = new Order(++lastId, customer, cart.lines(), cart.totalCents());
        orders.put(order.id(), order);
        change(order, customer.charge(order.totalCents()) ? OrderStatus.PAID : OrderStatus.CANCELLED);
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
        change(order, OrderStatus.RUNNING);
        List<String> results = new ArrayList<>();
        try {
            for (OrderLine line : order.lines()) results.add(line.service().run(line.input()));
            change(order, OrderStatus.DELIVERED);
        } catch (IllegalArgumentException badInput) {
            // A failed order is not billed, and half-finished results are not handed over.
            order.customer().refund(order.totalCents());
            change(order, OrderStatus.FAILED);
            results = List.of("Failed: " + badInput.getMessage());
        }
        return results;
    }

    public void cancel(int orderId) {
        Order order = find(orderId);
        boolean wasPaid = order.status() == OrderStatus.PAID;
        change(order, OrderStatus.CANCELLED);
        if (wasPaid) order.customer().refund(order.totalCents());
    }

    public Order find(int orderId) {
        Order order = orders.get(orderId);
        if (order == null) throw new IllegalArgumentException("No order #" + orderId);
        return order;
    }

    private void change(Order order, OrderStatus next) {
        order.moveTo(next);
        inbox.tellCustomer(order);
        opsScreen.refresh(order);
        billingLog.record(order);
    }
}
