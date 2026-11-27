# Laboratory 1 Report: Parking Fee Calculator

**Language:** Java  
**Topic:** Application of SOLID design principles  
**Selected principles:** SRP, OCP, and DIP

## 1. Aim of the Laboratory Work

The aim of this laboratory work is to demonstrate three SOLID principles in a small object-oriented application: the Single Responsibility Principle (SRP), the Open/Closed Principle (OCP), and the Dependency Inversion Principle (DIP). The implementation uses six Java files and requires no frameworks, database, or external dependencies.

## 2. Project Idea and Selection


| Project idea | Basic functionality | Possible extension |
| --- | --- | --- |
| Parking Fee Calculator | Calculate a fee from vehicle type and parking duration | Add a pricing policy for another vehicle type |


These are alternative concepts for a minimal lab, rather than additional features of the implemented application. The **Parking Fee Calculator** is selected because its rules are easy to understand and verify, while different vehicle rates provide a clear reason to separate pricing policies from the calculation service.

## 3. Project Description and Requirements

The application calculates the parking fee for a car, motorcycle, or truck. The user selects a vehicle from a console menu and enters the parking duration in hours. The application then displays the fee in Moldovan lei (MDL).

| Menu option | Vehicle | Hourly rate |
| --- | --- | --- |
| 1 | Car | 10 MDL |
| 2 | Motorcycle | 5 MDL |
| 3 | Truck | 20 MDL |

The calculation follows the formula:

**Parking fee = parking hours × hourly rate**

The duration must be positive and finite. Fractional hours are allowed and charged proportionally; for example, a car parked for 2.5 hours costs 25.00 MDL. Decimal input uses a point. The result is displayed with two decimal places.

Each execution performs one calculation. An invalid vehicle choice or invalid duration produces an error message and ends the program. The user can run the program again to retry. Reservations, payments, parking-space management, and data storage are outside the scope of this lab.

## 4. Project Structure

| File | Responsibility |
| --- | --- |
| `PricingPolicy.java` | Defines the common operation for calculating a fee |
| `CarPricing.java` | Implements the car pricing rule |
| `MotorcyclePricing.java` | Implements the motorcycle pricing rule |
| `TruckPricing.java` | Implements the truck pricing rule |
| `ParkingService.java` | Validates duration and coordinates calculation through a pricing policy |
| `Main.java` | Handles console input/output and creates the application objects |

### Class Diagram

```mermaid
classDiagram
    class PricingPolicy {
        <<interface>>
        +calculateFee(double hours) double
    }
    class CarPricing
    class MotorcyclePricing
    class TruckPricing
    class ParkingService {
        -PricingPolicy pricingPolicy
        +ParkingService(PricingPolicy pricingPolicy)
        +calculateFee(double hours) double
    }
    class Main {
        +main(String[] args) void
    }
    PricingPolicy <|.. CarPricing
    PricingPolicy <|.. MotorcyclePricing
    PricingPolicy <|.. TruckPricing
    ParkingService --> PricingPolicy : uses
    Main ..> ParkingService : creates
    Main ..> CarPricing : creates
    Main ..> MotorcyclePricing : creates
    Main ..> TruckPricing : creates
```


## 5. Implemented SOLID Principles

### 5.1. SRP — Single Responsibility Principle

**Definition:** A class should have one responsibility and one reason to change.

The application separates console interaction, calculation coordination, and vehicle-specific pricing. `Main` handles the console workflow. `ParkingService` handles the fee calculation use case, including duration validation. Each pricing class contains the rule for one vehicle type.

For example, `CarPricing` contains only the car pricing rule:

```java
public class CarPricing implements PricingPolicy {
    @Override
    public double calculateFee(double hours) {
        return hours * 10;
    }
}
```

This class does not read input, display messages, or select a vehicle. If the car rate changes, `CarPricing` changes. If the wording of a console prompt changes, `Main` changes. This separation keeps unrelated changes in different classes.

### 5.2. OCP — Open/Closed Principle

**Definition:** Software entities should be open for extension but closed for modification.

`ParkingService` calculates fees through the `PricingPolicy` interface. It does not contain a sequence of conditions for car, motorcycle, and truck rates.

The shared contract is:

```java
public interface PricingPolicy {
    double calculateFee(double hours);
}
```

The following method from `ParkingService` delegates the actual pricing rule to the selected policy:

```java
public double calculateFee(double hours) {
    if (!Double.isFinite(hours) || hours <= 0) {
        throw new IllegalArgumentException("Parking hours must be a positive, finite number.");
    }
    double fee = pricingPolicy.calculateFee(hours);
    if (!Double.isFinite(fee)) {
        throw new IllegalArgumentException("Parking hours are too large.");
    }
    return fee;
}
```

`MotorcyclePricing` supplies a different calculation through the same interface:

```java
public class MotorcyclePricing implements PricingPolicy {
    @Override
    public double calculateFee(double hours) {
        return hours * 5;
    }
}
```

Another vehicle type could be supported by adding another implementation of `PricingPolicy`. The service and existing pricing classes would remain unchanged. The menu and object creation in `Main` would still need to be updated to expose the new option. Thus, OCP is demonstrated specifically by the extensible pricing calculation, rather than by claiming that every part of the application can remain unchanged.

### 5.3. DIP — Dependency Inversion Principle

**Definition:** High-level modules should depend on abstractions rather than concrete low-level implementations. Details should conform to those abstractions.

`ParkingService` is the high-level calculation service. The vehicle pricing classes supply the concrete calculation details. The service depends on `PricingPolicy`, so it does not need to know which vehicle pricing class it receives.

The following excerpt shows the service's dependency and constructor:

```java
private final PricingPolicy pricingPolicy;

public ParkingService(PricingPolicy pricingPolicy) {
    this.pricingPolicy = pricingPolicy;
}
```

In `Main`, the menu selects an implementation and stores it in a variable of type `PricingPolicy`. That object is passed to the service:

```java
ParkingService service = new ParkingService(policy);
```

Passing the dependency through the constructor is called **constructor injection**. No dependency-injection framework is needed. `Main` connects the concrete objects, while the calculation service remains dependent on the interface.

## 6. Why LSP and ISP Are Not Separate Demonstrations

The laboratory scope requires three principles, so SRP, OCP, and DIP are the explicit design objectives. This does not mean that the other two principles are deliberately violated. SOLID principles can overlap in the same design.

### 6.1. LSP — Liskov Substitution Principle

LSP requires implementations or subtypes to be usable in place of their abstraction without breaking the behavior expected by the caller. It applies to interface implementations as well as class inheritance.

The three pricing policies can be used by `ParkingService` through the same interface, and all calculate a fee for the validated duration. This is consistent with LSP. However, the lab does not include a separate behavioral-contract example or a substitution problem that needs to be corrected. Introducing extra types solely for such a demonstration would increase the scope without helping the basic parking calculation.

Therefore, LSP is not presented as a fourth independently demonstrated principle, even though the design supports substitution.

### 6.2. ISP — Interface Segregation Principle

ISP states that clients should not be forced to depend on methods they do not use.

`PricingPolicy` already contains only one method, `calculateFee`, which is needed by the service and implemented by every pricing class. There is no large interface containing unrelated operations, such as payment processing or ticket printing, that would need to be divided into smaller interfaces.

The design is consistent with ISP, but there is no meaningful interface-segregation problem to demonstrate separately. Adding unnecessary methods and interfaces would make this minimal lab more complex.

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
```

## 8. Verification

The project was compiled successfully with OpenJDK 25.0.1. The following ten execution checks passed during implementation:

| Vehicle choice | Hours | Observed result |
| --- | --- | --- |
| 1 | 2.5 | 25.00 MDL |
| 2 | 2 | 10.00 MDL |
| 3 | 3 | 60.00 MDL |
| 1 | 0 | Positive, finite duration error |
| 1 | -1 | Positive, finite duration error |
| 1 | abc | Invalid duration error |
| 4 | Not entered | Invalid vehicle choice error |
| 1 | NaN | Positive, finite duration error |
| 1 | Infinity | Positive, finite duration error |
| 1 | 1e308 | Duration too large error |

The application uses `double` to keep the example simple and formats the displayed fee to two decimal places. It does not implement a production financial rounding policy.

## 9. Conclusion

The Parking Fee Calculator demonstrates SRP by separating responsibilities, OCP by allowing additional pricing policies without changing the calculation service, and DIP by making the service depend on a pricing interface. Its six-file structure provides a small, explainable example of these principles while keeping the functionality limited to one parking fee calculation per run.
