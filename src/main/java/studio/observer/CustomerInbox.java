package studio.observer;

import java.util.ArrayList;
import java.util.List;
import studio.domain.Order;

/** ConcreteObserver: messages the customer reads later. */
public class CustomerInbox implements OrderObserver {
    private final List<String> messages = new ArrayList<>();

    @Override
    public void update(Order order) {
        messages.add("Order #" + order.id() + " is now " + order.status());
    }

    public List<String> messages() { return List.copyOf(messages); }
}
