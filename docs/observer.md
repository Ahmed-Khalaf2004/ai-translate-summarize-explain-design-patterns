# Observer: order updates

| | |
|---|---|
| Pattern | Observer |
| Problem before | `OrderDesk` called the inbox, the operator screen and the billing log by name after every status change |
| Why it fits | One order changes, several independent parts react, and who listens can change while the program runs |
| Alternative rejected | Each part asks every order for its status again and again: wasted work, and changes between two checks are missed |
| Principles | Strive for loosely coupled designs; program to an interface; encapsulate what varies; open for extension, closed for modification |

## Before

```java
private void change(Order order, OrderStatus next) {
    order.moveTo(next);
    inbox.tellCustomer(order);
    opsScreen.refresh(order);
    billingLog.record(order);
}
```

`OrderDesk` knew three concrete classes and three method names. A fourth listener meant editing it. Code that called `order.moveTo` directly told nobody.

## After

```java
public void moveTo(OrderStatus next) {
    if (!status.canMoveTo(next)) {
        throw new IllegalStateException("Order #" + id + " cannot go from " + status + " to " + next);
    }
    status = next;
    notifyObservers();
}
```

```mermaid
classDiagram
    class Subject {
        <<interface>>
        +registerObserver(OrderObserver)
        +removeObserver(OrderObserver)
        +notifyObservers()
    }
    class OrderObserver {
        <<interface>>
        +update(Order)
    }
    class Order {
        -List~OrderObserver~ observers
        +moveTo(OrderStatus)
    }
    Subject <|.. Order
    Subject --> OrderObserver : observers
    OrderObserver <|.. CustomerInbox
    OrderObserver <|.. OpsScreen
    OrderObserver <|.. BillingLog
```

```mermaid
sequenceDiagram
    participant Desk as OrderDesk
    participant Order
    participant Inbox as CustomerInbox
    participant Screen as OpsScreen
    participant Billing as BillingLog
    Desk->>Order: moveTo(PAID)
    Order->>Order: notifyObservers()
    Order->>Inbox: update(order)
    Order->>Screen: update(order)
    Order->>Billing: update(order)
    Billing->>Order: status(), totalCents()
```

| Role | Class | Responsibility |
|---|---|---|
| Subject | `Subject` | Register, remove, notify |
| Concrete subject | `Order` | Owns the status and announces each accepted change |
| Observer | `OrderObserver` | The one method every listener has |
| Concrete observers | `CustomerInbox`, `OpsScreen`, `BillingLog` | React in their own way |

## Push or pull

`update(Order)` hands over the order, and each observer pulls what it needs from it. Pushing a fixed list of values would force every observer to change whenever one of them needs a new value. The price is that observers can see the whole public side of `Order`.

## Trade-offs

- Reading `moveTo` no longer shows who reacts; `Main` does, because the listeners are registered from there.
- An observer that throws an exception stops the ones after it. The three observers here only write to memory, so no extra handling was added.

## Tests

`OrderObserverTest` covers registering, removing, registering twice, an observer that removes itself while being notified, and a rejected change that must stay silent.
