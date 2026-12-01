# Parking Fee Calculator

Java console project covering four laboratories:

- [Lab 1: SOLID](lab1.md)
- [Lab 2: Creational patterns](lab2.md)
- [Lab 3: Structural patterns](lab3.md) — Decorator, Facade, Proxy

- [Lab 4: Behavioral patterns](lab4.md) — Command, State, Observer

Our numbering starts at 1; the teacher's numbering starts at 0.

## Build and test

Requires a JDK supporting Java 8 or newer. From the project directory:

```sh
sh run-tests.sh
```

This compiles the demos and runs the original 102 checks, nine structural tests and six behavioral tests. It needs no external libraries.

## Run

For Lab 4 run `java -cp out/classes app.Lab4Main`. Select a vehicle, hours and extras, then record payment and release the vehicle. In IntelliJ, run `src/app/Lab4Main.java`.

For Lab 3:

```sh
java -cp out/classes app.Lab3Main
```

Choose role `1`, vehicle `1`, hours `2`, extras `3`: the fee is **35.00 MDL**, with one registered ticket. Role `2` gives visitors a price estimate. Only attendants can register tickets. Roles are simulated, not authenticated. Extras cost 5 MDL for covered parking and 10 MDL for charging, each once per ticket. This is a simplified charging surcharge, not energy metering.

The previous demo remains available:

```sh
java -cp out/classes app.Main
```

## Project layout

IntelliJ uses `src/` as its source root and `tests/` as its test root. The three Java packages are `app` (console demos), `domain` (tickets, base pricing and parking operations), and `patterns` (session creators, pricing decorators, facade and proxy). Open this directory as the IntelliJ project and run the main method in `Lab3Main.java` for Lab 3 or `Main.java` for Lab 2.

The test suites are in `tests/`. The reports embed their UML diagrams from `images/`. The [Lab 3 results](tests/lab3-results.txt) include test and console output checks.
