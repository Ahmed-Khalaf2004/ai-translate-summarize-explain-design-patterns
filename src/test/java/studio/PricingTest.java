package studio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import studio.domain.Cart;
import studio.service.ReviewCodeService;
import studio.service.SummarizeService;
import studio.strategy.BulkPricing;
import studio.strategy.PricingStrategy;
import studio.strategy.StudentPricing;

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
        cart.setPricingStrategy(new StudentPricing());
        assertEquals(770, cart.totalCents());
    }

    @Test
    void bulkStartsAtThreeServices() {
        Cart two = cart(2);
        two.setPricingStrategy(new BulkPricing());
        assertEquals(600, two.totalCents());
        Cart three = cart(3);
        three.setPricingStrategy(new BulkPricing());
        assertEquals(765, three.totalCents());
    }

    @Test
    void pricingCanChangeWhileTheCartIsInUse() {
        Cart cart = cart(3);
        cart.setPricingStrategy(new StudentPricing());
        assertEquals(630, cart.totalCents());
        cart.setPricingStrategy(new BulkPricing());
        assertEquals(765, cart.totalCents());
    }

    @Test
    void cartAcceptsAPricingItHasNeverSeen() {
        PricingStrategy oneDollarOff = new PricingStrategy() {
            @Override
            public String label() { return "one dollar off"; }

            @Override
            public int totalCents(int subtotalCents, int serviceCount) { return subtotalCents - 100; }
        };
        Cart cart = cart(1);
        cart.setPricingStrategy(oneDollarOff);
        assertEquals(200, cart.totalCents());
    }
}
