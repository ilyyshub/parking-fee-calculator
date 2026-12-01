# Laboratory 4 - Behavioral design patterns

## 1. Objective and domain

The staff desk handles one parking ticket from fee calculation through vehicle release. An unpaid ticket can be paid once. A paid ticket can be closed once. Staff may finish the demo early. Payment is recorded locally and the session lasts for one program run.

The project keeps the same three packages. `app` contains the console and receipt display, `domain` contains the checkout and its lifecycle, and `patterns` contains the commands and listener contract. The earlier vehicle creators, pricing decorators and registration facade calculate the amount and register the ticket. Lab 4 then opens a checkout for that amount. Existing vehicle pricing is also an example of Strategy from earlier labs.

## 2. Implemented patterns

The class diagrams below show relevant members only. Compartments separate names, attributes and operations. Visibility uses `+` for public, `-` for private and `~` for package access. A dashed line with a hollow triangle denotes interface realization. A solid navigable association shows a held reference, with its role and multiplicity beside the arrow pointing to its destination.

### Command - represent a staff action

![Command class diagram](images/lab4-command.png)

The console is the invoker. It prepares a payment command and a release command for the current checkout (the receiver). Either object can be passed to the same invocation line, `selected.execute()`. Constructing a command alone never changes the ticket.

```java
@Override
public void execute() {
    checkout.recordPayment();
}
```

This is the payment command's entire action. The release command delegates to a different receiver method. The shared interface lets the menu choose an action now and execute it later. The cost is a small class per action. A new command can reuse the invoker contract, though offering it in the menu requires a new menu choice. [Command interface](src/patterns/CheckoutCommand.java) · [Payment](src/patterns/RecordPayment.java) · [Release](src/patterns/ReleaseVehicle.java)

### State - enforce the ticket lifecycle

![State class diagram](images/lab4-state.png)

![Ticket checkout state machine](images/lab4-lifecycle.png)

`TicketCheckout` is the context. The three enum constants in `CheckoutState` each override the operations for paying and exiting. An unpaid ticket rejects exit, a paid ticket rejects another payment, and a closed ticket rejects both operations. Rejection preserves the current state. The initial pseudostate in the diagram leads to UNPAID. CLOSED is terminal for this session.

```java
public void releaseVehicle() {
    changeTo(state.exit());
}
```

Java dispatches `exit()` to the current state. Only PAID returns CLOSED. If the current state throws, `changeTo` never runs. This keeps the rules consistent for the console and any other command caller. The enum suits this small, fixed set of stages. Adding a stage requires editing the enum and reviewing its transitions. [State behavior](src/domain/CheckoutState.java) · [Context](src/domain/TicketCheckout.java)

### Observer - display a receipt after success

![Observer class diagram](images/lab4-observer.png)

The checkout is the publisher. A subscriber implements `CheckoutListener`. The console subscribes a `CheckoutReceipt` when it opens the checkout. That listener prints the fee after payment and confirms release after closing. Additional listeners can subscribe to the same checkout.

```java
private void changeTo(CheckoutState next) {
    state = next;
    for (CheckoutListener listener : new ArrayList<>(listeners)) {
        listener.onChange(next, fee);
    }
}
```

Updating the state before sending the notification lets a listener read the committed value. Iterating a snapshot allows a listener to unsubscribe during delivery. Subscribers can change independently of payment and release logic. Delivery is synchronous, so a slow listener delays the caller and a throwing listener could interrupt delivery to later listeners. [Listener interface](src/patterns/CheckoutListener.java) · [Receipt](src/app/CheckoutReceipt.java)

## 3. Walkthrough and verification

From the project root, run:

```sh
sh run-tests.sh
java -cp out/classes app.Lab4Main
```

Choose car (1), two hours (2), and both extras (3). The facade registers a ticket for **35 MDL**. Choose release (2) and the unpaid state refuses. Choose payment (1) and the payment command asks the checkout to record payment. UNPAID returns PAID and the listener prints the receipt. A second payment is refused. Release (2) now closes the ticket and the listener confirms release. Staff can also choose 0 to finish early.

| Test pair | What the checks establish |
| --- | --- |
| Command | Constructing a payment request has no effect until execution. A single invoker executes two different requests in order. |
| State | Early exit and duplicate payment preserve the current state. Both operations on a closed ticket are rejected. |
| Observer | Two listeners receive the same successful transitions and fee. Failed operations and removed subscriptions produce no notification for that listener. |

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

## 5. Conclusion

One payment action uses all three patterns. Command carries the request, State decides whether payment is valid at this point, and Observer reports the successful change. This separation makes failure easy to demonstrate: attempting release too early changes neither the ticket state nor the receipt history.
