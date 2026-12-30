package studio.app;

import java.util.Scanner;
import studio.domain.Catalogue;
import studio.domain.Customer;
import studio.notification.BillingLog;
import studio.notification.CustomerInbox;
import studio.notification.OpsScreen;

/** The only place that decides which concrete objects work together. */
public class Main {
    public static void main(String[] args) {
        CustomerInbox inbox = new CustomerInbox();
        OpsScreen opsScreen = new OpsScreen();
        BillingLog billingLog = new BillingLog();
        OrderDesk desk = new OrderDesk(inbox, opsScreen, billingLog);
        Customer customer = new Customer("Guest", 5000);
        new ConsoleApp(new Scanner(System.in), System.out, Catalogue.standard(), customer,
                inbox, opsScreen, billingLog, desk).run();
    }
}
