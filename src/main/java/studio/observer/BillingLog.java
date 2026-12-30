package studio.observer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import studio.domain.Money;
import studio.domain.Order;
import studio.domain.OrderStatus;

/** ConcreteObserver: reacts to money movements only and ignores every other change. */
public class BillingLog implements OrderObserver {
    private final List<String> entries = new ArrayList<>();
    private final Set<Integer> chargedOrders = new HashSet<>();

    @Override
    public void update(Order order) {
        if (order.status() == OrderStatus.PAID) {
            chargedOrders.add(order.id());
            entries.add("#" + order.id() + " charged " + Money.format(order.totalCents()));
        } else if (order.status() == OrderStatus.CANCELLED || order.status() == OrderStatus.FAILED) {
            // An order cancelled before payment has nothing to give back.
            if (chargedOrders.remove(order.id())) {
                entries.add("#" + order.id() + " refunded " + Money.format(order.totalCents()));
            }
        }
    }

    public List<String> entries() { return List.copyOf(entries); }
}
