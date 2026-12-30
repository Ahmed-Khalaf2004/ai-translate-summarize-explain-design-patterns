# Strategy: pricing plans

| | |
|---|---|
| Pattern | Strategy |
| Problem before | `Cart.totalCents()` held every discount rule in one `if/else` |
| Why it fits | The plans are different algorithms for one job, and the customer switches between them while shopping |
| Alternative rejected | Subclasses such as `StudentCart` and `BulkCart`: a cart cannot change its class after it is filled |
| Principles | Encapsulate what varies; program to an interface; favor composition over inheritance; open for extension, closed for modification |

## Before

```java
public int totalCents() {
    int subtotal = subtotalCents();
    if (plan.equals("student")) {
        return subtotal - subtotal * 30 / 100;
    } else if (plan.equals("bulk")) {
        return lines.size() >= 3 ? subtotal - subtotal * 15 / 100 : subtotal;
    } else {
        return subtotal;
    }
}
```

Every new plan edits this method and the menu check in `ConsoleApp`. A misspelled plan name is not an error either: it silently charges the full price.

## After

```java
public int totalCents() { return pricing.totalCents(subtotalCents(), lines.size()); }
```

```mermaid
classDiagram
    class Cart {
        -PricingStrategy pricing
        +setPricingStrategy(PricingStrategy)
        +totalCents() int
    }
    class PricingStrategy {
        <<interface>>
        +label() String
        +totalCents(int subtotalCents, int serviceCount) int
    }
    Cart --> PricingStrategy : pricing
    PricingStrategy <|.. StandardPricing
    PricingStrategy <|.. StudentPricing
    PricingStrategy <|.. BulkPricing
```

| Role | Class | Responsibility |
|---|---|---|
| Context | `Cart` | Knows the lines, asks the current plan for the total |
| Strategy | `PricingStrategy` | The contract every plan follows |
| Concrete strategies | `StandardPricing`, `StudentPricing`, `BulkPricing` | One rule each |
| Client | `Main`, `ConsoleApp` | Creates the plans and lets the customer choose |

## Trade-offs

- Three small classes replace six lines. With two fixed plans that never change, the `if/else` would be the better choice.
- `serviceCount` is passed to every plan although only `BulkPricing` reads it. That is the cost of one shared interface.

## Tests

`PricingTest` covers each plan, changing the plan on a filled cart, and a plan that `Cart` has never seen.
