# Laboratory 4 - Behavioral design patterns

## 1. Objective and domain

The staff desk handles one parking ticket from fee calculation through vehicle release. An unpaid ticket can be paid once. A paid ticket can be closed once. Staff may finish the demo early. Payment is recorded locally and the session lasts for one program run.

The project keeps the same three packages. `app` contains the console and receipt display, `domain` contains the checkout and its lifecycle, and `patterns` contains the commands and listener contract. The earlier vehicle creators, pricing decorators and registration facade calculate the amount and register the ticket. Lab 4 then opens a checkout for that amount. Existing vehicle pricing is also an example of Strategy from earlier labs.

## 2. Implemented patterns

The class diagrams below show relevant members only. Compartments separate names, attributes and operations. Visibility uses `+` for public, `-` for private and `~` for package access. A dashed line with a hollow triangle denotes interface realization. A solid navigable association shows a held reference, with its role and multiplicity beside the arrow pointing to its destination.

### Command - represent a staff action

![Command class diagram](images/lab4-command.png)

The console is the invoker. It prepares a payment command and a release command for the current checkout (the receiver). Either object can be passed to the same invocation line, `selected.execute()`. Constructing a command alone never changes the ticket.

[Source excerpt](src/patterns/RecordPayment.java)

```java
public final class RecordPayment implements CheckoutCommand {
    private final TicketCheckout checkout;

    public RecordPayment(TicketCheckout checkout) {
        this.checkout = checkout;
    }

    @Override
    public void execute() {
        checkout.recordPayment();
    }
}
```

The constructor binds the request to one checkout. When the invoker calls `execute()`, the receiver applies the payment rules. The same invoker can run `ReleaseVehicle` through the [command interface](src/patterns/CheckoutCommand.java).

**Verification.** The first test creates a payment request and checks that the ticket stays unpaid until execution. The second runs payment and release through a list of commands and checks that the checkout reaches CLOSED.

```text
PASS Command: constructing a request has no effect
PASS Command: one invoker runs two different requests
```

### State - enforce the ticket lifecycle

![State class diagram](images/lab4-state.png)

![Ticket checkout state machine](images/lab4-lifecycle.png)

`TicketCheckout` is the context. The three enum constants in `CheckoutState` each override the operations for paying and exiting. An unpaid ticket rejects exit, a paid ticket rejects another payment, and a closed ticket rejects both operations. Rejection preserves the current state. The initial pseudostate in the diagram leads to UNPAID. CLOSED is terminal for this session.

[Source excerpt](src/domain/CheckoutState.java)

```java
UNPAID {
    @Override
    CheckoutState pay() {
        return PAID;
    }

    @Override
    CheckoutState exit() {
        throw new IllegalStateException("Record payment before releasing the vehicle.");
    }
},
PAID {
    @Override
    CheckoutState pay() {
        throw new IllegalStateException("Payment has already been recorded.");
    }

    @Override
    CheckoutState exit() {
        return CLOSED;
    }
},
```

The [checkout context](src/domain/TicketCheckout.java) asks its current state to handle an action. For the same exit request, UNPAID throws before any update while PAID returns CLOSED.

**Verification.** The first test checks the state immediately after each rejected request: early exit leaves it UNPAID and a second payment leaves it PAID. The second tries both actions after release and checks that the ticket stays CLOSED.

```text
PASS State: unpaid exit and repeated payment are rejected
PASS State: closed tickets reject both requests
```

### Observer - display a receipt after success

![Observer class diagram](images/lab4-observer.png)

The checkout is the publisher. A subscriber implements `CheckoutListener`. The console subscribes a `CheckoutReceipt` when it opens the checkout. That listener prints the fee after payment and confirms release after closing. Additional listeners can subscribe to the same checkout.

[Source excerpt](src/domain/TicketCheckout.java)

```java
public void subscribe(CheckoutListener listener) {
    listeners.add(Objects.requireNonNull(listener));
}

public void unsubscribe(CheckoutListener listener) {
    listeners.remove(listener);
}

public void recordPayment() {
    changeTo(state.pay());
}

public void releaseVehicle() {
    changeTo(state.exit());
}

private void changeTo(CheckoutState next) {
    state = next;
    for (CheckoutListener listener : new ArrayList<>(listeners)) {
        listener.onChange(next, fee);
    }
}
```

After a successful transition the publisher stores the new state, takes a snapshot of the subscribers, and sends each one the state and fee. Each subscriber implements [CheckoutListener](src/patterns/CheckoutListener.java), so the publisher can deliver the event without knowing how [the receipt](src/app/CheckoutReceipt.java) displays it.

**Verification.** The first test attaches two listeners and checks the event order, the fee of 35 MDL, and that the new state is already visible during notification. The second verifies that a rejected release sends no event and that a removed listener receives no closing event.

```text
PASS Observer: two listeners receive committed changes and the fee
PASS Observer: rejected requests and removed subscriptions stay silent
```

## 3. Walkthrough and verification

From the project root, run:

```sh
sh run-tests.sh
java -cp out/classes app.Lab4Main
```

Choose car (1), two hours (2), and both extras (3). The facade registers a ticket for **35 MDL**. Choose release (2) and the unpaid state refuses. Choose payment (1) and the payment command asks the checkout to record payment. UNPAID returns PAID and the listener prints the receipt. A second payment is refused. Release (2) now closes the ticket and the listener confirms release. Staff can also choose 0 to finish early.

[Test source](tests/BehavioralPatternsTest.java) · [Recorded output](tests/lab4-results.txt) · [Console entry point](src/app/Lab4Main.java)

## 4. Other behavioral patterns to know

| Pattern | Intent | Parking example |
| --- | --- | --- |
| Chain of Responsibility | Pass a request through linked handlers until handled or stopped. | Validate a permit, then send eligible requests to a zone checker. |
| Interpreter | Represent grammar rules as objects that evaluate expressions. | Evaluate a tariff expression such as “weekend AND electric”. |
| Iterator | Traverse a collection through a common traversal interface. | Walk registered tickets without depending on their storage type. |
| Mediator | Centralize how several peers coordinate. | Coordinate a gate, payment terminal and display through a lane controller. |
| Memento | Capture an object's state so it can be restored later. | Save and restore a draft ticket before registration. |
| Strategy | Supply interchangeable algorithms through one contract. | The earlier vehicle-specific pricing policies implement this idea. |
| Template Method | Define an algorithm's sequence in a base method and let subclasses customize steps. | Fix a receipt-generation sequence but override how each format renders totals. |
| Visitor | Add operations over different element types through double dispatch. | Run an audit over several ticket types by giving each an accept method. |

## 5. Conclusions and design limits

The most delicate part of checkout is deciding when a receipt may be printed. For example, releasing an unpaid vehicle must leave the ticket unpaid and must produce no release confirmation. The context first asks the state to validate the request, then stores the accepted transition, and only then notifies listeners. Testing both the state and the events exposes an ordering error that checking the console message alone could miss.

Three changes would bring the design closer to the assignment rubric:

- **Command.** The menu currently executes each request immediately. A staff action history could record successful commands and provide a practical reason to keep them after execution. A rejected release should leave that history untouched.
- **State.** The enum implements the three stages through overridden methods. A separate state interface with three concrete classes would meet the requested class structure and allow an additional state to be defined without editing an enum.
- **Observer.** The running application has one concrete observer, the receipt display. The tests exercise multiple subscribers using lambdas. A second application observer could maintain a checkout activity log, allowing staff to review events independently of what appeared on the terminal.
