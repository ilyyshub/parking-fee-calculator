import domain.CarPricing;
import domain.MotorcyclePricing;
import domain.ParkingLot;
import domain.ParkingOperations;
import domain.ParkingService;
import domain.PricingPolicy;
import domain.TruckPricing;
import patterns.CarParkingSessionCreator;
import patterns.ChargingPricing;
import patterns.CoveredParkingPricing;
import patterns.ParkingAccessProxy;
import patterns.ParkingFacade;
import patterns.ParkingSessionCreator;
import patterns.PricingDecorator;

import java.util.ArrayList;
import java.util.List;

public class StructuralPatternsTest {
    private static int tests;
    public static void main(String[] args) {
        decoratorIndividualFees();
        decoratorBothOrders();
        facadeOrdersCalculationBeforeRegistration();
        facadeRejectsInvalidInputBeforeSubsystemCalls();
        facadeDoesNotRegisterFailedCalculation();
        proxyBlocksWithoutDelegation();
        proxyPassesArgumentsAndResultUnchanged();
        integratedFlowReusesFactoryAndSingleton();
        extensionNeedsOnlyNewDecorator();
        System.out.println("Passed " + tests + " structural tests.");
    }
    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Check failed");
    }
    private static void passed(String name) { tests++; System.out.println("PASS " + name); }
    private static void rejects(Class<? extends Throwable> type, Runnable action) {
        try { action.run(); } catch (Throwable e) {
            if (type.isInstance(e)) return;
            throw new AssertionError("Unexpected exception", e);
        }
        throw new AssertionError("Expected " + type.getSimpleName());
    }
    private static void decoratorIndividualFees() {
        check(new CoveredParkingPricing(new CarPricing()).calculateFee(2) == 25);
        check(new ChargingPricing(new CarPricing()).calculateFee(2) == 30);
        check(new ChargingPricing(new MotorcyclePricing()).calculateFee(1.5) == 17.5);
        passed("decoratorIndividualFees");
    }
    private static void decoratorBothOrders() {
        PricingPolicy a = new ChargingPricing(new CoveredParkingPricing(new CarPricing()));
        PricingPolicy b = new CoveredParkingPricing(new ChargingPricing(new CarPricing()));
        check(a.calculateFee(2) == 35 && b.calculateFee(2) == 35);
        passed("decoratorBothOrders");
    }
    private static void facadeOrdersCalculationBeforeRegistration() {
        List<String> events = new ArrayList<>();
        ParkingOperations facade = new ParkingFacade("Car", hours -> {
            events.add("calculate"); check(hours == 2); return 20;
        }, ticket -> {
            check(events.size() == 1); check(ticket.getHours() == 2);
            check(ticket.getVehicleType().equals("Car")); events.add("register");
        });
        check(facade.park(2) == 20);
        check(events.toString().equals("[calculate, register]"));
        passed("facadeOrdersCalculationBeforeRegistration");
    }
    private static void facadeRejectsInvalidInputBeforeSubsystemCalls() {
        ParkingOperations facade = new ParkingFacade("Car", h -> {
            throw new AssertionError("Pricing must not run");
        }, t -> { throw new AssertionError("Registration must not run"); });
        for (double h : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY})
            rejects(IllegalArgumentException.class, () -> facade.park(h));
        passed("facadeRejectsInvalidInputBeforeSubsystemCalls");
    }
    private static void facadeDoesNotRegisterFailedCalculation() {
        ParkingOperations facade = new ParkingFacade("Truck", new TruckPricing(), t -> {
            throw new AssertionError("Failed calculation must not register");
        });
        rejects(IllegalArgumentException.class, () -> facade.park(Double.MAX_VALUE));
        passed("facadeDoesNotRegisterFailedCalculation");
    }
    private static void proxyBlocksWithoutDelegation() {
        ParkingOperations proxy = new ParkingAccessProxy(h -> {
            throw new AssertionError("Unauthorized call reached service");
        }, () -> false);
        rejects(SecurityException.class, () -> proxy.park(2));
        passed("proxyBlocksWithoutDelegation");
    }
    private static void proxyPassesArgumentsAndResultUnchanged() {
        int[] calls = {0};
        ParkingOperations proxy = new ParkingAccessProxy(h -> {
            check(h == 2.5); calls[0]++; return 42.5;
        }, () -> true);
        check(proxy.park(2.5) == 42.5 && calls[0] == 1);
        passed("proxyPassesArgumentsAndResultUnchanged");
    }
    private static void integratedFlowReusesFactoryAndSingleton() {
        ParkingSessionCreator creator = new CarParkingSessionCreator();
        ParkingService base = creator.createParkingService();
        PricingPolicy price = new ChargingPricing(new CoveredParkingPricing(base::calculateFee));
        ParkingLot lot = ParkingLot.getInstance();
        int before = lot.getTicketCount();
        ParkingOperations facade = new ParkingFacade(creator.getVehicleType(), price, lot::registerTicket);
        rejects(SecurityException.class, () -> new ParkingAccessProxy(facade, () -> false).park(2));
        check(lot.getTicketCount() == before);
        check(new ParkingAccessProxy(facade, () -> true).park(2) == 35);
        check(lot.getTicketCount() == before + 1);
        passed("integratedFlowReusesFactoryAndSingleton");
    }
    private static void extensionNeedsOnlyNewDecorator() {
        // A new variant supplied without changing production classes.
        class ValetPricing extends PricingDecorator {
            ValetPricing(PricingPolicy wrapped) { super(wrapped); }
            public double calculateFee(double hours) { return wrapped.calculateFee(hours) + 7; }
        }
        ParkingOperations facade = new ParkingFacade("Car", new ValetPricing(new CarPricing()), t -> {});
        check(facade.park(2) == 27);
        passed("extensionNeedsOnlyNewDecorator");
    }
}
