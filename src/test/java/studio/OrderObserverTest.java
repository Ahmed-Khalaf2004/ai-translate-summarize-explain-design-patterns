package studio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import studio.domain.Customer;
import studio.domain.Order;
import studio.domain.OrderLine;
import studio.domain.OrderStatus;
import studio.observer.CustomerInbox;
import studio.observer.OpsScreen;
import studio.observer.OrderObserver;
import studio.service.SummarizeService;

class OrderObserverTest {
    private final Order order = new Order(7, new Customer("Sara", 1000),
            List.of(new OrderLine(new SummarizeService(), "Hi.")), 300);

    @Test
    void everyRegisteredObserverHearsTheChange() {
        CustomerInbox inbox = new CustomerInbox();
        OpsScreen screen = new OpsScreen();
        order.registerObserver(inbox);
        order.registerObserver(screen);
        order.moveTo(OrderStatus.PAID);
        assertEquals(List.of("Order #7 is now PAID"), inbox.messages());
        assertEquals(OrderStatus.PAID, screen.board().get(7));
    }

    @Test
    void removedObserverHearsNothingMore() {
        CustomerInbox inbox = new CustomerInbox();
        order.registerObserver(inbox);
        order.moveTo(OrderStatus.PAID);
        order.removeObserver(inbox);
        order.moveTo(OrderStatus.RUNNING);
        assertEquals(1, inbox.messages().size());
    }

    @Test
    void registeringTwiceDoesNotDuplicateMessages() {
        CustomerInbox inbox = new CustomerInbox();
        order.registerObserver(inbox);
        order.registerObserver(inbox);
        order.moveTo(OrderStatus.PAID);
        assertEquals(1, inbox.messages().size());
    }

    @Test
    void observerMayRemoveItselfDuringTheNotification() {
        List<OrderStatus> heard = new ArrayList<>();
        OrderObserver onlyOnce = new OrderObserver() {
            @Override
            public void update(Order changed) {
                heard.add(changed.status());
                changed.removeObserver(this);
            }
        };
        order.registerObserver(onlyOnce);
        order.registerObserver(changed -> heard.add(changed.status()));
        order.moveTo(OrderStatus.PAID);
        order.moveTo(OrderStatus.RUNNING);
        assertEquals(List.of(OrderStatus.PAID, OrderStatus.PAID, OrderStatus.RUNNING), heard);
    }

    @Test
    void rejectedChangeIsNotAnnounced() {
        CustomerInbox inbox = new CustomerInbox();
        order.registerObserver(inbox);
        assertThrows(IllegalStateException.class, () -> order.moveTo(OrderStatus.DELIVERED));
        assertTrue(inbox.messages().isEmpty());
    }
}
