package studio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import studio.app.OrderDesk;
import studio.domain.Cart;
import studio.domain.Customer;
import studio.domain.Order;
import studio.domain.OrderStatus;
import studio.notification.BillingLog;
import studio.notification.CustomerInbox;
import studio.notification.OpsScreen;
import studio.service.SummarizeService;
import studio.service.TranslateService;

class OrderFlowTest {
    private final CustomerInbox inbox = new CustomerInbox();
    private final OpsScreen opsScreen = new OpsScreen();
    private final BillingLog billingLog = new BillingLog();
    private final Customer customer = new Customer("Sara", 1000);
    private OrderDesk desk;

    @BeforeEach
    void createDesk() { desk = new OrderDesk(inbox, opsScreen, billingLog); }

    private Cart cartWith(String text) {
        Cart cart = new Cart();
        cart.add(new SummarizeService(), text);
        return cart;
    }

    @Test
    void paidOrderIsDeliveredWithItsResult() {
        Order order = desk.placeAndPay(customer, cartWith("Patterns help. They also cost."));
        assertEquals(List.of("Summary: Patterns help."), desk.runNext().orElseThrow());
        assertEquals(OrderStatus.DELIVERED, order.status());
        assertEquals(700, customer.balanceCents());
        assertEquals(List.of("Order #1 is now PAID", "Order #1 is now RUNNING", "Order #1 is now DELIVERED"),
                inbox.messages());
        assertEquals(OrderStatus.DELIVERED, opsScreen.board().get(1));
    }

    @Test
    void cancellingAPaidOrderReturnsTheMoney() {
        Order order = desk.placeAndPay(customer, cartWith("Hi."));
        desk.cancel(order.id());
        assertEquals(1000, customer.balanceCents());
        assertEquals(List.of("#1 charged $3.00", "#1 refunded $3.00"), billingLog.entries());
    }

    @Test
    void failedServiceReturnsTheMoney() {
        Order order = desk.placeAndPay(customer, cartWith("  "));
        assertEquals(List.of("Failed: nothing to summarize"), desk.runNext().orElseThrow());
        assertEquals(OrderStatus.FAILED, order.status());
        assertEquals(1000, customer.balanceCents());
    }

    @Test
    void orderIsCancelledWhenTheBalanceIsTooLow() {
        Order order = desk.placeAndPay(new Customer("Poor", 100), cartWith("Hi."));
        assertEquals(OrderStatus.CANCELLED, order.status());
        assertTrue(billingLog.entries().isEmpty());
    }

    @Test
    void deliveredOrderCannotBeCancelled() {
        Order order = desk.placeAndPay(customer, cartWith("Hi."));
        desk.runNext();
        assertThrows(IllegalStateException.class, () -> desk.cancel(order.id()));
        assertEquals(700, customer.balanceCents());
    }

    @Test
    void emptyCartIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> desk.placeAndPay(customer, new Cart()));
    }

    @Test
    void unknownWordsStayVisibleInATranslation() {
        assertEquals("Translation: bonjour [dear] ami", new TranslateService().run("Hello dear friend"));
    }
}
