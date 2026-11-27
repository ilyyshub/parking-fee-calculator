# Laboratory 2 Report: Parking Fee Calculator

**Language:** Java  
**Topic:** Creational Design Patterns  
**Selected patterns:** Factory Method, Builder, and Singleton

## 1. Aim of the Laboratory Work

The aim of this laboratory work is to demonstrate three creational design patterns in a small object-oriented application: Factory Method, Builder, and Singleton. The project extends the Parking Fee Calculator developed for the previous laboratory work while preserving its pricing rules and separation of responsibilities.

Factory Method controls the creation of vehicle-specific pricing policies. Builder constructs parking tickets with required and optional information. Singleton provides one shared parking lot that stores registered tickets. The implementation uses twelve application Java files and one test file, with no frameworks, database, or external dependencies.

## 2. Project Idea and Selection

| Project idea | Basic functionality | Possible extension |
| --- | --- | --- |
| Parking Fee Calculator | Calculate a fee from vehicle type and parking duration | Create vehicle-specific pricing policies, build parking tickets, and register tickets in one shared parking lot |

The **Parking Fee Calculator** is selected because it provides clear examples of different object-creation responsibilities. Cars, motorcycles, and trucks require different pricing policies. Parking tickets contain required information and can also include optional details. A single parking facility provides a shared place to register those tickets.

Reusing the previous project also makes it possible to demonstrate how creational patterns can be added to an existing design. The pricing interface and calculation service continue to perform their original roles, while the new classes organize object creation and ticket registration.

## 3. Project Description and Requirements

The application calculates the parking fee for a car, motorcycle, or truck. The user selects a vehicle from a console menu and enters the parking duration in hours. The application builds a ticket, calculates the fee in Moldovan lei (MDL), registers the ticket, and displays the fee and the number of registered tickets.

| Menu option | Vehicle | Hourly rate |
| --- | --- | --- |
| 1 | Car | 10 MDL |
| 2 | Motorcycle | 5 MDL |
| 3 | Truck | 20 MDL |

The calculation follows the formula:

**Parking fee = parking hours × hourly rate**

The duration must be positive and finite. Fractional hours are allowed and charged proportionally; for example, a car parked for 2.5 hours costs 25.00 MDL. Decimal input uses a point. The result is displayed with two decimal places. If a finite duration produces an infinite calculated fee, the application rejects it as too large.

A ticket requires a nonblank vehicle type and a positive, finite duration. The builder also supports an optional license plate and parking zone. These optional values are available through the Java API; the console asks only for vehicle type and duration. Optional text defaults to an empty string, explicit null values are rejected, and text values are trimmed.

Each execution performs one calculation. An invalid vehicle choice or invalid duration produces an error message and ends the program. A ticket is registered only after the fee has been calculated successfully.

The parking lot stores tickets in memory for the current application process. A normal successful console execution therefore displays one registered ticket. Multiple calculations in the same process share the same registry, while restarting the application starts a new registry. The count represents registered calculation tickets, not occupied parking spaces. Reservations, payments, vehicle exits, and persistent storage are outside the scope of this lab.

## 4. Project Structure

| File | Responsibility |
| --- | --- |
| `PricingPolicy.java` | Defines the common operation for calculating a fee |
| `CarPricing.java` | Implements the car pricing rule |
| `MotorcyclePricing.java` | Implements the motorcycle pricing rule |
| `TruckPricing.java` | Implements the truck pricing rule |
| `ParkingService.java` | Validates duration and coordinates calculation through a pricing policy |
| `ParkingSessionCreator.java` | Declares the factory method and creates a service using the resulting policy |
| `CarParkingSessionCreator.java` | Creates the car pricing policy |
| `MotorcycleParkingSessionCreator.java` | Creates the motorcycle pricing policy |
| `TruckParkingSessionCreator.java` | Creates the truck pricing policy |
| `ParkingTicket.java` | Defines an immutable ticket and its nested Builder |
| `ParkingLot.java` | Provides the Singleton instance and shared ticket registry |
| `Main.java` | Handles console input/output and connects the application objects |
| `tests/ParkingPatternsTest.java` | Verifies the patterns, calculations, validation, and console behavior |

### Class Diagram

![Project structure UML class diagram](images/project-structure.png)

The diagram identifies the nested builder as `ParkingTicket.Builder`.

## 5. Implemented Creational Design Patterns

The following UML class diagrams show each pattern using the project's classes. Member visibility is marked with `+` for public, `#` for protected, and `-` for private. Hollow-triangle arrows show inheritance or interface implementation, dashed arrows show dependencies, and a hollow diamond shows aggregation. Static members are underlined, and abstract operations are italicized.

### 5.1. Factory Method

**Definition:** Define a method for creating an object in a base class and allow subclasses to decide which concrete object to instantiate.

The application uses Factory Method to create vehicle-specific pricing policies. `PricingPolicy` is the product interface, and `CarPricing`, `MotorcyclePricing`, and `TruckPricing` are the concrete products. `ParkingSessionCreator` is the abstract creator, and its subclasses provide the concrete creation logic.

#### UML Class Diagram — Factory Method

![Factory Method UML class diagram](images/factory-method.png)

`Main` selects a concrete creator. The inherited `createParkingService()` operation calls that creator's overridden `createPricingPolicy()` method, then passes the resulting product to `ParkingService`.

The base creator declares `createPricingPolicy()` and uses it when constructing a calculation service:

```java
public abstract class ParkingSessionCreator {
    public final ParkingService createParkingService() {
        // Factory Method: the subclass supplies the concrete pricing policy.
        return new ParkingService(createPricingPolicy());
    }

    protected abstract PricingPolicy createPricingPolicy();

    public abstract String getVehicleType();
}
```

The car creator supplies the car-specific implementation:

```java
public class CarParkingSessionCreator extends ParkingSessionCreator {
    @Override
    protected PricingPolicy createPricingPolicy() {
        return new CarPricing();
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }
}
```

The motorcycle and truck creators override the same method to return `MotorcyclePricing` and `TruckPricing`. In `Main`, the selected creator constructs the service through the inherited operation:

```java
ParkingService service = creator.createParkingService();
```

The factory method is specifically `createPricingPolicy()`. The menu switch selects a creator; the pattern is demonstrated by the overridden creation method in the creator hierarchy. Moving the switch into a utility class alone would not demonstrate this structure.

Another vehicle type can be supported by adding a pricing policy and a matching creator. The menu must still be updated to expose the new choice, but the base creator, existing policies, and calculation service remain unchanged. This preserves the extensibility demonstrated in the previous laboratory work.

### 5.2. Builder

**Definition:** Construct an object step by step, separating the construction process from the completed object.

The application uses `ParkingTicket.Builder` to construct an immutable `ParkingTicket`. Vehicle type and duration are required, while license plate and parking zone are optional. The builder gives each value a named construction step and validates the ticket when `build()` is called.

#### UML Class Diagram — Builder

![Builder UML class diagram](images/builder.png)

`ParkingTicket.builder()` creates the nested builder. `Main` configures it through chained methods, and `build()` creates the validated ticket through its private constructor. There is no separate Director class in this implementation.

The console constructs a ticket with the required values:

```java
ParkingTicket ticket = ParkingTicket.builder()
        .vehicleType(creator.getVehicleType())
        .hours(hours)
        .build();
```

The following Java API example also supplies optional details:

```java
ParkingTicket ticket = ParkingTicket.builder()
        .vehicleType("Car")
        .hours(2.5)
        .licensePlate("ABC123")
        .parkingZone("A")
        .build();
```

Each builder method stores a value and returns the same builder, allowing method calls to be chained. The final construction step is:

```java
public ParkingTicket build() {
    return new ParkingTicket(this);
}
```

The private `ParkingTicket` constructor validates and copies the builder's values. Missing or blank vehicle types, invalid durations, and null optional text values are rejected. The ticket class and its fields are final, and the public API exposes getters without setters. Changing or reusing a builder therefore does not change a ticket that has already been built.

Builder avoids a constructor containing several positional arguments and makes optional information easy to supply. A separate Director class is unnecessary here because `Main` already specifies the construction steps directly.

Ticket validation and fee validation serve different purposes. The builder verifies ticket data, while `ParkingService` also validates duration for callers that use the service directly and checks whether the calculated fee overflows. A valid ticket with an extremely large finite duration can still be rejected during calculation; it is not registered in that case.

### 5.3. Singleton

**Definition:** Ensure that a class has one shared instance and provide a controlled access point to that instance.

The application uses Singleton for `ParkingLot`, which represents the single parking facility managed by the program. The class is final, its constructor is private, and callers obtain its instance through `getInstance()`.

#### UML Class Diagram — Singleton

![Singleton UML class diagram](images/singleton.png)

The singleton reference belongs to the nested `ParkingLot.InstanceHolder` class. `ParkingLot.getInstance()` returns that reference, so callers share the same registry. The hollow diamond represents aggregation: tickets are created independently before being registered with the parking lot.

The following excerpt shows the instance-creation mechanism:

```java
private ParkingLot() {
}

// Initialized once, when getInstance() first accesses the holder.
private static class InstanceHolder {
    private static final ParkingLot INSTANCE = new ParkingLot();
}

public static ParkingLot getInstance() {
    return InstanceHolder.INSTANCE;
}
```

The holder class is initialized on first access. Java class initialization safely publishes the shared instance. Repeated calls to `getInstance()` return the same object within the same application class loader.

After successful calculation, `Main` registers the ticket with this shared instance:

```java
ParkingLot parkingLot = ParkingLot.getInstance();
parkingLot.registerTicket(ticket);
```

The registry methods are synchronized. `getTickets()` returns an unmodifiable copy of the list, preventing callers from changing the registry through the returned collection. Null tickets are rejected.

Singleton ensures that different parts of the running application use the same ticket registry. It does not preserve tickets after the application exits or share them between separate processes. Shared state can complicate testing and future extensions, so this choice relies on the project's single-facility assumption. An application managing several independent parking facilities would benefit from separate parking lot instances passed to their users.

## 6. Why the Other Creational Patterns Are Not Implemented

The laboratory scope requires three implemented creational patterns, so Factory Method, Builder, and Singleton are the selected design objectives. Prototype, Abstract Factory, and Object Pooling are explained below to distinguish their purposes and identify where they could apply.

### 6.1. Prototype

Prototype creates a new object by copying an existing object. A copy operation must specify which values are copied independently and which references, if any, are shared.

In this project, Prototype could be used to copy a saved parking-ticket template and then adjust the vehicle details or duration. The current tickets are small and are built directly from input, so copying an existing ticket would add little benefit. Because tickets are immutable, a future copy operation could return a prefilled builder for constructing a new ticket. No such operation is implemented in this lab.

### 6.2. Abstract Factory

Abstract Factory provides an interface for creating families of related products without exposing their concrete classes to the caller.

For example, standard and premium parking factories could each create a matching pricing policy and receipt formatter. This would be useful if several related object types needed to vary together. The current application varies only the pricing policy, so Factory Method provides a smaller solution. Adding related product families solely to demonstrate Abstract Factory would expand the application beyond its requirements.

Factory Method varies creation through subclass overrides. Abstract Factory groups the creation of several related products behind a factory interface.

### 6.3. Object Pooling

Object Pooling maintains a collection of reusable objects that clients borrow and return. It is useful when creating or destroying an object is expensive or when access to a resource must be limited.

If database storage were added, a connection pool could supply reusable database connections. The current pricing policies and tickets are inexpensive objects, and the application uses no external resources that require pooling. A ticket registry is not an object pool: it records tickets and does not lend them out for reuse.

## 7. Compilation and Execution

Install a JDK supporting Java 8 or newer. Open Terminal in the project folder and execute:

```sh
mkdir -p out/classes
javac -d out/classes src/*/*.java
java -cp out/classes app.Main
```

Example interaction:

```text
Parking Fee Calculator
1. Car - 10 MDL/hour
2. Motorcycle - 5 MDL/hour
3. Truck - 20 MDL/hour
Choose a vehicle (1-3): 1
Parking hours (for example, 2 or 1.5): 2.5
Parking fee: 25.00 MDL
Registered tickets: 1
```

The optional license plate and parking zone shown in the Builder example are configured through the Java API and do not add console prompts.

## 8. Verification

The project was compiled successfully with OpenJDK 25.0.1, including compilation targeting Java 8. The automated test suite passed **102 checks**, covering the three patterns, fee calculations, validation, and console behavior.

To compile and run the tests from the project folder:

```sh
mkdir -p out/classes
javac -d out/classes src/*/*.java tests/ParkingPatternsTest.java
java -cp out/classes ParkingPatternsTest
```

Expected output:

```text
Passed 102 checks.
```

The suite includes the following thirteen console scenarios:

| Vehicle choice | Hours | Observed result |
| --- | --- | --- |
| 1 | 2.5 | 25.00 MDL and one additional registered ticket |
| 2 | 2 | 10.00 MDL and one additional registered ticket |
| 3 | 3 | 60.00 MDL and one additional registered ticket |
| 1 | 0 | Positive, finite duration error; no ticket registered |
| 1 | -1 | Positive, finite duration error; no ticket registered |
| 1 | abc | Invalid duration error; no ticket registered |
| 4 | Not entered | Invalid vehicle choice error; no ticket registered |
| 1 | NaN | Positive, finite duration error; no ticket registered |
| 1 | Infinity | Positive, finite duration error; no ticket registered |
| 1 | 1e308 | Duration too large error; no ticket registered |
| End of input | Not entered | Program exits without registering a ticket |
| 1 | End of input | Program exits without registering a ticket |
| 2 with surrounding spaces | 1.5 with surrounding spaces | 7.50 MDL and one additional registered ticket |

Additional checks verify that each creator supplies the correct pricing behavior, a new creator can extend the design, the builder handles required and optional fields, and reusing a builder does not modify earlier tickets. Singleton checks verify instance identity, shared registration state, rejection of null tickets, and unmodifiable registry snapshots.

The console tests run multiple calculations in the same process, so the shared registry grows across successful scenarios. Separate normal console executions each start with an empty registry.

The application uses `double` to keep the example simple and formats the displayed fee to two decimal places. It does not implement a production financial rounding policy.

## 9. Conclusion

The Parking Fee Calculator demonstrates Factory Method by delegating pricing-policy creation to vehicle-specific creator subclasses, Builder by constructing validated immutable parking tickets through named steps, and Singleton by providing one shared parking lot and ticket registry. These additions preserve the existing pricing rules and calculation service while making object creation explicit.

The project also retains its original Strategy pattern through interchangeable pricing policies. Strategy is behavioral and is separate from the three creational patterns implemented for this laboratory work.
