# AI Task Studio

A console shop where customers order AI text and code services: **translate, summarize, explain and review**.
It is written in plain Java and grows one design pattern at a time. Each pattern enters the code only after a real problem asks for it.

The AI models are simulated, so the project runs offline, needs no API key and always gives the same answers.

## Run it

You need Java 17 or newer and Maven.

```bash
mvn package
```

```bash
java -jar target/ai-task-studio-0.2.0.jar
```

`mvn package` also runs the tests. Choose `1` in the menu to see the catalogue, `2` to add a service and `5` to pay.

```text
Choose> 4
  Summarize text  $3.00
  Review code  $8.00
  Subtotal $11.00
  Total    $7.70  (student)

Choose> 8
Results:
  Summary: Patterns solve common problems.
  Review: unfinished TODO; prints directly to the console
```

## Patterns so far

| Pattern | Problem it solves here | Code | Explanation |
|---|---|---|---|
| Strategy | Every new discount meant editing the cart | [`strategy/`](src/main/java/studio/strategy) | [docs/strategy.md](docs/strategy.md) |
| Observer | The order desk had to remember everyone who cares about an order | [`observer/`](src/main/java/studio/observer) | [docs/observer.md](docs/observer.md) |

Planned next: Decorator for paid add-ons, Facade for checkout, Adapter for an outside AI vendor, and a discussion of whether Singleton is worth using.

## Find your way

```text
src/main/java/studio/
  app/        Main wires the objects, ConsoleApp is the menu, OrderDesk moves orders along
  domain/     Catalogue, Category, Cart, Customer, Order
  service/    the AI tasks the studio sells
  strategy/   ways to calculate a price
  observer/   who gets told when an order changes
src/test/     tests, grouped by behaviour
docs/         whole-system diagram and one page per pattern
```

Start with [`Main.java`](src/main/java/studio/app/Main.java): it shows every object and how they are connected. The whole design is in [docs/architecture.md](docs/architecture.md).

The commit history follows the same order as the design: first a small version without patterns, then one commit per pattern, so each before and after can be read as a diff.
