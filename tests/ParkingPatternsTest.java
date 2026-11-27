import app.Main;
import domain.ParkingLot;
import domain.ParkingService;
import domain.ParkingTicket;
import domain.PricingPolicy;
import patterns.CarParkingSessionCreator;
import patterns.MotorcycleParkingSessionCreator;
import patterns.ParkingSessionCreator;
import patterns.TruckParkingSessionCreator;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ParkingPatternsTest {
    private static int checks;

    public static void main(String[] args) {
        testFactoryMethod();
        testBuilder();
        testSingleton();
        testConsole();
        System.out.println("Passed " + checks + " checks.");
    }

    private static void testFactoryMethod() {
        ParkingSessionCreator[] creators = {
            new CarParkingSessionCreator(),
            new MotorcycleParkingSessionCreator(),
            new TruckParkingSessionCreator()
        };
        String[] types = {"Car", "Motorcycle", "Truck"};
        double[] fees = {25.0, 12.5, 50.0};
        for (int i = 0; i < creators.length; i++) {
            check(types[i].equals(creators[i].getVehicleType()), "Correct vehicle type");
            ParkingService service = creators[i].createParkingService();
            check(service.calculateFee(2.5) == fees[i], "Correct fractional fee");
            for (double hours : new double[] {0, -1, Double.NaN, Double.POSITIVE_INFINITY, Double.MAX_VALUE}) {
                expectException(IllegalArgumentException.class, () -> service.calculateFee(hours));
            }
        }

        // Adding a new creator and policy requires no change to the base creator or service.
        ParkingSessionCreator busCreator = new ParkingSessionCreator() {
            @Override
            protected PricingPolicy createPricingPolicy() {
                return hours -> hours * 15;
            }

            @Override
            public String getVehicleType() {
                return "Bus";
            }
        };
        check(busCreator.createParkingService().calculateFee(2) == 30, "Creator supports extension");
    }

    private static void testBuilder() {
        ParkingTicket minimal = ParkingTicket.builder().vehicleType("Car").hours(2.5).build();
        check("Car".equals(minimal.getVehicleType()), "Required vehicle type");
        check(minimal.getHours() == 2.5, "Required duration");
        check(minimal.getLicensePlate().isEmpty(), "Default license plate");
        check(minimal.getParkingZone().isEmpty(), "Default parking zone");

        ParkingTicket.Builder builder = ParkingTicket.builder()
                .vehicleType(" Car ").hours(1.5).licensePlate(" ABC123 ").parkingZone(" A ");
        ParkingTicket first = builder.build();
        ParkingTicket second = builder.hours(3).licensePlate("XYZ789").build();
        check("Car".equals(first.getVehicleType()), "Vehicle type is trimmed");
        check("ABC123".equals(first.getLicensePlate()), "Optional license plate");
        check("A".equals(first.getParkingZone()), "Optional parking zone");
        check(first.getHours() == 1.5, "Built ticket is unaffected by builder reuse");
        check(second.getHours() == 3 && "XYZ789".equals(second.getLicensePlate()), "Builder can create another ticket");

        expectException(IllegalArgumentException.class, () -> ParkingTicket.builder().hours(1).build());
        expectException(IllegalArgumentException.class, () -> ParkingTicket.builder().vehicleType(" ").hours(1).build());
        expectException(IllegalArgumentException.class, () -> ParkingTicket.builder().vehicleType("Car").build());
        for (double hours : new double[] {0, -1, Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY}) {
            expectException(IllegalArgumentException.class,
                    () -> ParkingTicket.builder().vehicleType("Car").hours(hours).build());
        }
        expectException(IllegalArgumentException.class,
                () -> ParkingTicket.builder().vehicleType("Car").hours(1).licensePlate(null).build());
        expectException(IllegalArgumentException.class,
                () -> ParkingTicket.builder().vehicleType("Car").hours(1).parkingZone(null).build());
    }

    private static void testSingleton() {
        ParkingLot first = ParkingLot.getInstance();
        ParkingLot second = ParkingLot.getInstance();
        check(first == second, "Singleton identity");
        for (Constructor<?> constructor : ParkingLot.class.getDeclaredConstructors()) {
            if (!constructor.isSynthetic()) {
                check(Modifier.isPrivate(constructor.getModifiers()), "Private constructor");
            }
        }
        int initialCount = first.getTicketCount();
        ParkingTicket ticket = ParkingTicket.builder().vehicleType("Car").hours(2).build();
        first.registerTicket(ticket);
        check(second.getTicketCount() == initialCount + 1, "Registry is shared");
        List<ParkingTicket> snapshot = second.getTickets();
        check(snapshot.get(initialCount) == ticket, "Registered ticket is available");
        expectException(UnsupportedOperationException.class, () -> snapshot.clear());
        first.registerTicket(ParkingTicket.builder().vehicleType("Truck").hours(1).build());
        check(snapshot.size() == initialCount + 1, "Registry returns a stable snapshot");
        check(second.getTicketCount() == initialCount + 2, "Multiple tickets are retained");
        expectException(NullPointerException.class, () -> first.registerTicket(null));
        check(first.getTicketCount() == initialCount + 2, "Null ticket is not registered");
    }

    private static void testConsole() {
        String durationError = "Parking hours must be a positive, finite number.";
        checkConsole("1\n2.5\n", "Parking fee: 25.00 MDL", true);
        checkConsole("2\n2\n", "Parking fee: 10.00 MDL", true);
        checkConsole("3\n3\n", "Parking fee: 60.00 MDL", true);
        checkConsole("1\n0\n", durationError, false);
        checkConsole("1\n-1\n", durationError, false);
        checkConsole("1\nabc\n", "Invalid duration.", false);
        checkConsole("4\n", "Invalid vehicle choice.", false);
        checkConsole("1\nNaN\n", durationError, false);
        checkConsole("1\nInfinity\n", durationError, false);
        checkConsole("1\n1e308\n", "Parking hours are too large.", false);
        checkConsole("", "Choose a vehicle", false);
        checkConsole("1\n", "Parking hours", false);
        checkConsole(" 2 \n 1.5 \n", "Parking fee: 7.50 MDL", true);
    }

    private static void checkConsole(String input, String expected, boolean valid) {
        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;
        ByteArrayOutputStream capturedOutput = new ByteArrayOutputStream();
        int initialCount = ParkingLot.getInstance().getTicketCount();
        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(capturedOutput));
            Main.main(new String[0]);
        } finally {
            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
        String output = new String(capturedOutput.toByteArray(), StandardCharsets.UTF_8);
        check(output.contains(expected), "Expected console result: " + expected);
        check(output.contains("Parking fee:") == valid, "Only valid input displays a fee");
        check(output.contains("Registered tickets: " + (initialCount + 1)) == valid,
                "Only valid input displays the updated ticket count");
        check(ParkingLot.getInstance().getTicketCount() == initialCount + (valid ? 1 : 0),
                "Invalid input does not register a ticket");
    }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectException(Class<? extends Throwable> type, Runnable action) {
        checks++;
        try {
            action.run();
        } catch (Throwable exception) {
            if (type.isInstance(exception)) {
                return;
            }
            throw new AssertionError("Expected " + type.getSimpleName() + ", got " + exception, exception);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
}
