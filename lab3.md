# Laboratory 3 Report: Structural Design Patterns

## 1. Domain and objective

The Parking Fee Calculator calculates a car, motorcycle, or truck parking fee and registers a parking ticket. Base rates remain 10, 5, and 20 MDL per hour. This laboratory extends the existing SOLID and creational-patterns work with **Decorator, Facade, and Proxy**, interacting in one console workflow. The teacher numbers this assignment Lab 2 because numbering starts at zero; this repository calls it Lab 3.

The new functionality consists of two optional fixed surcharges and a simulated attendant/visitor permission. It does not require a database, graphical interface, or external library.

## 2. Changes and reuse

Lab 3 follows the Lab 2 layout. Application classes are grouped in `src/app/`, `src/domain/`, and `src/patterns/`. Both test suites are in `tests/`, and UML images are in `images/`.

Existing patterns remain active:

- **Factory Method:** the selected `ParkingSessionCreator` creates the base `ParkingService` with its vehicle-specific pricing policy.
- **Builder:** the Facade constructs a validated immutable `ParkingTicket`.
- **Singleton:** production registration uses `ParkingLot.getInstance()`.

`baseService::calculateFee` is a Java method reference implementing `PricingPolicy`. It lets the new wrappers call the factory-created service without changing its API. This is wiring, not a claimed fourth structural pattern.

Open `Lab3Main.java` in IntelliJ and run its main method. IntelliJ uses `src/` as the Java source root.

## 3. Decorator

### Problem and structure

Vehicle pricing already varies by vehicle. Adding a separate class for every vehicle/extras combination would multiply classes. Decorator wraps a `PricingPolicy` and adds behavior through that same interface, allowing runtime combinations.

- Component: `PricingPolicy`.
- Concrete components: existing `CarPricing`, `MotorcyclePricing`, `TruckPricing` (the demo accesses them through the factory-created service).
- Base decorator: `PricingDecorator`, holding another `PricingPolicy`.
- Concrete decorators: `CoveredParkingPricing` (+5 MDL) and `ChargingPricing` (+10 MDL).

![Decorator UML class diagram](images/lab3-decorator.png)

### Code

Source: [ChargingPricing.java](src/patterns/ChargingPricing.java).

```java
public final class ChargingPricing extends PricingDecorator {
    public ChargingPricing(PricingPolicy wrapped) {
        super(wrapped);
    }

    @Override
    public double calculateFee(double hours) {
        return wrapped.calculateFee(hours) + 10;
    }
}
```

The call to `wrapped.calculateFee(hours)` preserves the existing calculation; adding 10 supplies the extra behavior. Because the wrapper is itself a `PricingPolicy`, it can wrap another decorator.

For two car hours with both extras:

```text
Charging(Covered(Car))
Car: 2 × 10 = 20
Covered: 20 + 5 = 25
Charging: 25 + 10 = 35 MDL
```

These fixed additions commute, so swapping their order also gives 35. Decorators do not always commute: a percentage discount and a fixed surcharge could produce different totals in different orders.

### Advantages and disadvantages

Advantages: reuse existing rates; choose extras at runtime; combine extras without one subclass for each combination; add a new decorator without changing the calculation service or Facade.

Disadvantages: nested wrappers require tracing several calls; duplicate wrappers would charge twice; order can matter for future pricing rules. The console prevents accidental duplicates by offering each extra once. For a single permanent surcharge, this structure would be more work than a simple formula.

### Tests

- `decoratorIndividualFees`: checks each surcharge independently and a fractional motorcycle duration.
- `decoratorBothOrders`: verifies that both stacking orders produce 35 MDL.
- `extensionNeedsOnlyNewDecorator`: supplies a test-only valet decorator and uses the unchanged Facade.

## 4. Facade

### Problem and structure

Previously `Main` knew how to build a ticket, calculate its fee, and register it. `ParkingFacade.park(hours)` exposes one workflow operation and delegates those tasks to the existing subsystem. The Facade owns orchestration, not the pricing formulas or registry storage.

The client-facing interface is `ParkingOperations`. Pricing is injected as `PricingPolicy`; registration is injected as Java's `Consumer<ParkingTicket>` interface. Production supplies `lot::registerTicket`, while tests supply a recording stub. This avoids a hard-coded Singleton dependency inside the Facade.

![Facade UML class diagram](images/lab3-facade.png)

### Code

Excerpt from [ParkingFacade.java](src/patterns/ParkingFacade.java):

```java
@Override
public double park(double hours) {
    ParkingTicket ticket = ParkingTicket.builder()
            .vehicleType(vehicleType).hours(hours).build();
    // Reuse the original validation and overflow checks after all extras.
    double fee = new ParkingService(pricing).calculateFee(ticket.getHours());
    registry.accept(ticket);
    return fee;
}
```

The order is intentional: construct and validate the ticket, calculate successfully, then register. An invalid duration or overflow cannot produce a registered ticket.

The outer `ParkingService` checks the completed decorated fee; the factory-created inner service still checks the base fee. This small amount of repeated validation preserves the earlier source unchanged. A later refactor could expose policy composition more directly.

### Advantages and disadvantages

Advantages: the caller makes one operation; workflow order is centralized; pricing and registration can be replaced with test doubles; future clients can reuse the workflow.

Disadvantages: careless additions could turn it into a class that does everything; the simple API hides subsystem detail; current orchestration is not a database transaction. Keep rate formulas in policies and storage in the registry. A real payment or database failure would require additional transaction/error handling.

### Tests

- `facadeOrdersCalculationBeforeRegistration`: recording stubs prove calculation occurs before registration and receives the correct duration; the registered ticket contains the correct vehicle and hours.
- `facadeRejectsInvalidInputBeforeSubsystemCalls`: zero, negative, NaN, and infinite durations never reach pricing or registration.
- `facadeDoesNotRegisterFailedCalculation`: overflow leaves registration untouched.

## 5. Proxy

### Problem and structure

Visitors can request a price estimate. Attendants can register parking. The console sends registration requests through the Proxy, and the tests also exercise a denied registration directly. `ParkingAccessProxy` checks an injected permission rule before forwarding the request. Both the Proxy and real Facade implement `ParkingOperations`, so the client calls the same method regardless of the access-control wrapper.

![Proxy UML class diagram](images/lab3-proxy.png)

### Code

Excerpt from [ParkingAccessProxy.java](src/patterns/ParkingAccessProxy.java):

```java
@Override
public double park(double hours) {
    if (!canRegister.getAsBoolean()) {
        throw new SecurityException(
                "Access denied: only attendants can register parking.");
    }
    return realService.park(hours);
}
```

An unauthorized request never calls the real service. An authorized request passes through with the original hours and returns the original result.

### Advantages and disadvantages

Advantages: centralizes the permission check; leaves the Facade focused on its workflow; permits replacing the permission rule without modifying the Proxy; allows blocked and allowed behavior to be tested independently.

Disadvantages: another layer to trace; callers holding the real service could bypass the Proxy; a permission rule is only as trustworthy as its input. Selecting a role in the console is explicitly a demonstration, not secure authentication. Real access control would require trusted identity and controlled access to the underlying service.

Although Decorator and Proxy both wrap objects, their purposes differ: the decorators change the calculated fee; the Proxy controls whether the operation may happen at all.

### Tests

- `proxyBlocksWithoutDelegation`: a forbidden call throws and never invokes the stub service.
- `proxyPassesArgumentsAndResultUnchanged`: an allowed call forwards exactly once with unchanged hours and result.

## 6. Interaction and extension

```text
Lab3Main wires the objects
  → ParkingAccessProxy.park(hours)
    → ParkingFacade.park(hours)
      → ParkingTicket.Builder
      → ParkingService → ChargingPricing → CoveredParkingPricing
        → factory-created ParkingService → vehicle PricingPolicy
      → Consumer registration callback → Singleton ParkingLot
```

`integratedFlowReusesFactoryAndSingleton` proves that a denied call registers nothing, while an allowed two-hour car request with both decorators returns 35 MDL and adds exactly one ticket. All three structural patterns participate in the same path.

At runtime, consumers depend on `ParkingOperations`, `PricingPolicy`, `Consumer`, and `BooleanSupplier`. Concrete construction belongs in the console wiring. A new pricing wrapper can be added as a new class and passed to the existing subsystem; the extension test demonstrates this without edits to production classes. Exposing a new option in this fixed console menu would still require a menu/wiring edit. There is no claim that the menu discovers arbitrary new classes automatically. If the teacher interprets extension as requiring zero changes even to application wiring, use an extensible configuration/registration mechanism instead of the fixed menu.

## 7. Other structural patterns

| Pattern | Why it was not selected |
| --- | --- |
| Adapter | No incompatible external library is needed. The assignment excludes adapting a class invented solely for the example. |
| Bridge | There are no two substantial independent dimensions requiring separate hierarchies. The existing interchangeable pricing alone is not a Bridge demonstration. |
| Composite | The current domain has individual tickets, not a hierarchy of groups and items requiring uniform operations. |
| Flyweight | The application creates few small objects; shared intrinsic state would offer little measurable benefit. |

## 8. Build, run, and evidence

Run `sh run-tests.sh` from the repository root, then `java -cp out/classes app.Lab3Main`. The previous demo is still `java -cp out/classes app.Main`.

Test source: [StructuralPatternsTest.java](tests/StructuralPatternsTest.java). Recorded results: [test-results.txt](tests/lab3-results.txt). The custom Java test runner uses assertions that throw on failure and exits unsuccessfully if a test fails; no JUnit dependency is needed.

The original suite passes 102 checks. The new suite passes nine named tests, including at least two tests for each selected pattern and an integration test. See the recorded log for the names and outcomes; it also includes console scenario checks.

## 9. Conclusions and tradeoffs

The main design challenge is introducing useful wrappers without duplicating or rewriting the existing lab. Reusing the original service through a method reference preserves its Factory Method, while the Facade supplies one understandable operation. Keeping registration behind a callback makes order and failure behavior easy to test.

The result demonstrates three different purposes: Decorator adds fee behavior, Facade simplifies a multi-step workflow, and Proxy controls access to that workflow. The extra classes are justified for this lab, although a program that will forever have only one calculation would need less abstraction.

For further development, trusted authentication, a configurable menu, and a deliberate monetary rounding policy would be sensible. Persistent storage and payments are outside this lab's scope. This conclusion describes implementation tradeoffs; the student should add their own experience and be ready to explain and extend the code during the defense.
