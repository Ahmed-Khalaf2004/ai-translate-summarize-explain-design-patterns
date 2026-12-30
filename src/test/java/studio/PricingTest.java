package studio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import studio.domain.Cart;
import studio.service.ReviewCodeService;
import studio.service.SummarizeService;

class PricingTest {
    private Cart cart(int summaries) {
        Cart cart = new Cart();
        for (int i = 0; i < summaries; i++) cart.add(new SummarizeService(), "text");
        return cart;
    }

    @Test
    void standardIsTheDefault() { assertEquals(600, cart(2).totalCents()); }

    @Test
    void studentPaysThirtyPercentLess() {
        Cart cart = cart(1);
        cart.add(new ReviewCodeService(), "code");
        cart.setPlan("student");
        assertEquals(770, cart.totalCents());
    }

    @Test
    void bulkStartsAtThreeServices() {
        Cart two = cart(2);
        two.setPlan("bulk");
        assertEquals(600, two.totalCents());
        Cart three = cart(3);
        three.setPlan("bulk");
        assertEquals(765, three.totalCents());
    }
}
