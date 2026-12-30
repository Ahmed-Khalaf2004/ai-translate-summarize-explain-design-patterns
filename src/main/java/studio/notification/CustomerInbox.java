package studio.notification;

import java.util.ArrayList;
import java.util.List;
import studio.domain.Order;

/** Messages the customer reads later. */
public class CustomerInbox {
    private final List<String> messages = new ArrayList<>();

    public void tellCustomer(Order order) {
        messages.add("Order #" + order.id() + " is now " + order.status());
    }

    public List<String> messages() { return List.copyOf(messages); }
}
