# Architecture

## What the system does

- A **customer** browses a catalogue, fills a cart, chooses a pricing plan, pays from a prepaid balance and reads messages about the order.
- An **operator** runs the oldest paid order and watches a status screen and a billing log.

## Assumptions

- One customer uses the console at a time, and nothing is stored after the program ends.
- The AI services are simulated. Their results are simple on purpose; the design around them is the subject.
- Prices are whole cents.

## Class diagram

```mermaid
classDiagram
    class ConsoleApp
    class OrderDesk {
        +placeAndPay(Customer, Cart) Order
        +runNext() Optional
        +cancel(int)
    }
    class Catalogue
    class Category
    class AiService {
        <<interface>>
        +name() String
        +priceCents() int
        +run(String) String
    }
    class Cart {
        +add(AiService, String)
        +setPricingStrategy(PricingStrategy)
        +totalCents() int
    }
    class PricingStrategy {
        <<interface>>
        +totalCents(int, int) int
    }
    class Subject {
        <<interface>>
    }
    class OrderObserver {
        <<interface>>
        +update(Order)
    }
    class Order {
        +moveTo(OrderStatus)
    }

    ConsoleApp --> OrderDesk
    ConsoleApp --> Catalogue
    ConsoleApp --> Cart
    Catalogue *-- Category
    Category *-- Category : subcategories
    Category o-- AiService
    AiService <|.. SummarizeService
    AiService <|.. TranslateService
    AiService <|.. ExplainCodeService
    AiService <|.. ReviewCodeService
    Cart --> PricingStrategy : pricing
    PricingStrategy <|.. StandardPricing
    PricingStrategy <|.. StudentPricing
    PricingStrategy <|.. BulkPricing
    OrderDesk --> Order : orders
    Order --> Customer
    Order *-- OrderLine
    OrderLine --> AiService
    Subject <|.. Order
    Order --> OrderObserver : observers
    OrderObserver <|.. CustomerInbox
    OrderObserver <|.. OpsScreen
    OrderObserver <|.. BillingLog
```

## Life of an order

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> PAID: payment accepted
    CREATED --> CANCELLED: balance too low
    PAID --> RUNNING: operator runs it
    PAID --> CANCELLED: customer cancels, refund
    RUNNING --> DELIVERED: all results ready
    RUNNING --> FAILED: bad input, refund
    DELIVERED --> [*]
    CANCELLED --> [*]
    FAILED --> [*]
```

## Where a pattern was not used

- **Order status is an enum.** A status only decides which status may follow. Separate state classes would add six files and no new behaviour.
- **The catalogue is a plain tree.** The only shared operation is listing services, so a common interface for categories and services is not needed yet.
- **The four AI services share an interface and nothing more.** They are different products the customer buys, not different ways to do one job, so they are not presented as a Strategy.
