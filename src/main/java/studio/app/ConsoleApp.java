package studio.app;

import java.io.PrintStream;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import studio.domain.Cart;
import studio.domain.Catalogue;
import studio.domain.Category;
import studio.domain.Customer;
import studio.domain.Money;
import studio.domain.Order;
import studio.domain.OrderLine;
import studio.observer.BillingLog;
import studio.observer.CustomerInbox;
import studio.observer.OpsScreen;
import studio.service.AiService;
import studio.strategy.PricingStrategy;

/** Text menu. It reads and prints only; decisions live in the domain classes. */
public class ConsoleApp {
    private static final String MENU = """

            1 Browse catalogue     5 Place order and pay
            2 Add to cart          6 Cancel order
            3 Choose pricing       7 My inbox
            4 View cart            8 Operator: run next order
            0 Exit                 9 Operator: screen and billing
                                   m Mute messages for an order""";

    private final Scanner in;
    private final PrintStream out;
    private final Catalogue catalogue;
    private final Customer customer;
    private final CustomerInbox inbox;
    private final OpsScreen opsScreen;
    private final BillingLog billingLog;
    private final OrderDesk desk;
    private final List<PricingStrategy> pricings;
    private Cart cart = new Cart();

    public ConsoleApp(Scanner in, PrintStream out, Catalogue catalogue, Customer customer,
                      CustomerInbox inbox, OpsScreen opsScreen, BillingLog billingLog, OrderDesk desk,
                      List<PricingStrategy> pricings) {
        this.in = in;
        this.out = out;
        this.catalogue = catalogue;
        this.customer = customer;
        this.inbox = inbox;
        this.opsScreen = opsScreen;
        this.billingLog = billingLog;
        this.desk = desk;
        this.pricings = pricings;
    }

    public void run() {
        out.println("AI Task Studio. Welcome, " + customer.name() + "!");
        while (true) {
            out.println(MENU);
            String choice = ask("Choose");
            if (choice == null || choice.equals("0")) break;
            try {
                handle(choice);
            } catch (IllegalArgumentException | IllegalStateException problem) {
                out.println("! " + problem.getMessage());
            }
        }
        out.println("Goodbye!");
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> showCategory(catalogue.root(), "");
            case "2" -> addToCart();
            case "3" -> choosePricing();
            case "4" -> showCart();
            case "5" -> placeOrder();
            case "6" -> desk.cancel(number("Order number"));
            case "7" -> printAll("Inbox", inbox.messages());
            case "8" -> runNext();
            case "9" -> showOperatorView();
            case "m" -> muteOrder();
            default -> out.println("! Unknown option: " + choice);
        }
    }

    private void showCategory(Category category, String indent) {
        out.println(indent + category.name());
        List<AiService> all = catalogue.allServices();
        for (AiService service : category.services()) {
            out.println(indent + "  " + (all.indexOf(service) + 1) + ") " + service.name()
                    + "  " + Money.format(service.priceCents()));
        }
        for (Category child : category.subcategories()) showCategory(child, indent + "  ");
    }

    private void addToCart() {
        List<AiService> all = catalogue.allServices();
        int number = number("Service number");
        if (number < 1 || number > all.size()) throw new IllegalArgumentException("No service " + number);
        String text = ask("Your text");
        cart.add(all.get(number - 1), text == null ? "" : text);
        out.println("Added: " + all.get(number - 1).name());
    }

    private void choosePricing() {
        for (int i = 0; i < pricings.size(); i++) out.println("  " + (i + 1) + ") " + pricings.get(i).label());
        int number = number("Pricing number");
        if (number < 1 || number > pricings.size()) throw new IllegalArgumentException("No pricing " + number);
        cart.setPricingStrategy(pricings.get(number - 1));
        out.println("Pricing: " + cart.pricingLabel());
    }

    private void showCart() {
        for (OrderLine line : cart.lines()) {
            out.println("  " + line.service().name() + "  " + Money.format(line.service().priceCents()));
        }
        out.println("  Subtotal " + Money.format(cart.subtotalCents()));
        out.println("  Total    " + Money.format(cart.totalCents()) + "  (" + cart.pricingLabel() + ")");
    }

    private void placeOrder() {
        Order order = desk.placeAndPay(customer, cart);
        cart = new Cart();
        out.println("Order #" + order.id() + " " + order.status() + ", "
                + Money.format(order.totalCents()) + ". Balance " + Money.format(customer.balanceCents()));
    }

    private void muteOrder() {
        Order order = desk.find(number("Order number"));
        order.removeObserver(inbox);
        out.println("You will get no more messages about order #" + order.id());
    }

    private void runNext() {
        Optional<List<String>> results = desk.runNext();
        if (results.isEmpty()) out.println("No paid orders are waiting.");
        else printAll("Results", results.get());
    }

    private void showOperatorView() {
        out.println("Screen:");
        opsScreen.board().forEach((id, status) -> out.println("  #" + id + " " + status));
        printAll("Billing", billingLog.entries());
    }

    private void printAll(String title, List<String> lines) {
        out.println(title + ":");
        if (lines.isEmpty()) out.println("  (empty)");
        for (String line : lines) out.println("  " + line);
    }

    private int number(String question) {
        String answer = ask(question);
        try {
            return Integer.parseInt(answer == null ? "" : answer);
        } catch (NumberFormatException notANumber) {
            throw new IllegalArgumentException("Please type a number");
        }
    }

    /** Returns null at the end of the input, so the app also works with a piped script. */
    private String ask(String question) {
        out.print(question + "> ");
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }
}
