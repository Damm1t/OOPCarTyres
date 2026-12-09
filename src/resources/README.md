# Car tyre ordering

A Java console shop sells summer, winter and all-season car tyres. Each order contains one to five tyres of the same range, size and specification. A customer can edit one order at a time and start another after checkout or cancellation.

## Run in IntelliJ IDEA

1. Open the repository folder containing **CarTyres.iml** in IntelliJ IDEA.
2. Select an installed **JDK 17 or newer** as the Project SDK. The project uses Java 17 language features and requires only the standard library.
3. Run the **Tyre Shop** configuration, or open `src/tyreshop/Main.java` and run `public static void main(String[] args)`. Enter menu numbers in the Run console.

From the project folder, the following commands also work in a terminal with a JDK on the path.

```text
javac -encoding UTF-8 -d out -sourcepath src src/tyreshop/Main.java
java -cp out tyreshop.Main
```

## How an order works

Choose a range and size, then a quantity. The console shows a price as each choice is made. On the order screen, the customer can change size or quantity, replace a fitting package, or add or remove 12-month puncture cover. Each change shows the selections, unit price and revised total. Undo restores the last effective change. Going back or repeating a selection preserves the undo history.

| Catalogue choice | Price per tyre in UZS |
| --- | ---: |
| Summer / winter / all-season, at the base size | 420,000 / 540,000 / 485,000 |
| 185/65 R15 / 205/55 R16 / 225/45 R17 surcharge | 0 / 60,000 / 115,000 |
| Supply only / fit and balance / fit, balance and recycle | 0 / 35,000 / 45,000 |
| Optional puncture cover | 25,000 |

One fitting package applies to every tyre in the order. Choosing a new package replaces the previous one. A covered tyre can also have a fitting package. All prices are fictional, in whole Uzbek soʻm (UZS). The ranges, sizes and services form a demonstration catalogue. There are no additional taxes or fees in this simulation.

Review the order before paying. The cash simulation checks the amount tendered and calculates change. The card simulation lets the user approve or decline the payment without entering card details. A failed or abandoned payment leaves the order open. A successful payment prints one numbered receipt. Cancelling an order asks for confirmation. Drafts and receipt numbers exist only for the current session.

## Design patterns

| Category | Pattern and code | Why it fits this order |
| --- | --- | --- |
| Creational | **Builder** in `TyreOrder.Builder` | A tyre range and size are required. Quantity, fitting and cover have defaults. Named methods assemble a quote step by step. `build()` produces an immutable order. `toBuilder()` copies its choices so an edit can produce a new quote while undo retains the old one. |
| Structural | **Decorator** in `Tyre`, `StockTyre`, `TyreDecorator`, `FittedTyre` and `CoveredTyre` | Fitting and cover can be bought independently or together. Each decorator delegates to the wrapped tyre, then adds its own fee and description. The same price calculation works for a bare tyre and either combination of extras. |
| Behavioural | **Strategy** in `PaymentMethod`, `CashPayment` and `CardPayment` | Checkout selects a payment method and invokes `pay` through the interface. Cash needs a tendered amount and change calculation. The card terminal needs an approval result. Both report success through the same contract. |

## OOP in the code

- **Encapsulation.** Order fields are private and final. The builder checks the quantity range. Callers read the total through `total()` and revise selections using a fresh builder.
- **Inheritance.** Both concrete decorators extend `TyreDecorator`. Their overrides call the parent's methods to reuse the wrapped tyre's price and description.
- **Abstraction.** `Tyre` defines the component contract. `PaymentMethod` defines the checkout contract. The order and checkout depend on these interfaces for their respective calculations and payment decisions.
- **Polymorphism.** Calling `unitPrice()` on the order's `Tyre` field dispatches to the configured object. Calling `pay()` on the selected `PaymentMethod` dispatches to the cash or card implementation.

## Worked checkout and repeatable checks

Four winter tyres in 205/55 R16 start at 600,000 UZS each. Fitting with recycling adds 45,000 and puncture cover adds 25,000 per tyre. The receipt total is **2,680,000 UZS**. Undoing the cover before checkout restores **2,580,000 UZS**.

The checks exercise all 270 catalogue combinations, replacing a fitting package while preserving puncture cover, and 18 scripted console sessions. One session declines a card, cancels the order, then verifies that only the next successful order gets a receipt. Run these commands from the project folder.

```text
javac -encoding UTF-8 -d out -sourcepath src checks/PricingChecks.java checks/OrderChecks.java
java -cp out OrderChecks
```

## Diagram and version history

`src/resources/ClassDiagram.png` depicts the 16 production types, including the nested builder, in three UML views. The test runners are in `checks`. View the current project history in IntelliJ’s Git Log or run `git log --oneline --graph --all`. Capture the submission screenshot from that history after the group’s reviews and changes are merged.

### Group Git authors and student IDs

| Git author name exactly as shown in the log | Student ID |
| --- | --- |
| [Enter member's Git author name] | [Enter student ID] |

Add one row for each group member. The initial implementation commits use the author **Codex** for AI-assisted work. The group should enter its own author names and IDs here and refresh the Git log image after its contributions are committed.
