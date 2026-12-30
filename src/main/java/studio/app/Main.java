package studio.app;

import java.util.List;
import java.util.Scanner;
import studio.domain.Catalogue;
import studio.domain.Customer;
import studio.notification.BillingLog;
import studio.notification.CustomerInbox;
import studio.notification.OpsScreen;
import studio.strategy.BulkPricing;
import studio.strategy.PricingStrategy;
import studio.strategy.StandardPricing;
import studio.strategy.StudentPricing;

/** The only place that decides which concrete objects work together. */
public class Main {
    public static void main(String[] args) {
        CustomerInbox inbox = new CustomerInbox();
        OpsScreen opsScreen = new OpsScreen();
        BillingLog billingLog = new BillingLog();
        OrderDesk desk = new OrderDesk(inbox, opsScreen, billingLog);
        Customer customer = new Customer("Guest", 5000);
        // A new discount is one new class plus one entry in this list.
        List<PricingStrategy> pricings =
                List.of(new StandardPricing(), new StudentPricing(), new BulkPricing());
        new ConsoleApp(new Scanner(System.in), System.out, Catalogue.standard(), customer,
                inbox, opsScreen, billingLog, desk, pricings).run();
    }
}
