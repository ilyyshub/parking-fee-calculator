import domain.CheckoutState;
import domain.TicketCheckout;
import patterns.CheckoutCommand;
import patterns.CheckoutListener;
import patterns.RecordPayment;
import patterns.ReleaseVehicle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BehavioralPatternsTest {
    public static void main(String[] args) {
        check("Command: constructing a request has no effect", () -> {
            TicketCheckout checkout = new TicketCheckout(35);
            CheckoutCommand pay = new RecordPayment(checkout);
            expect(checkout.getState() == CheckoutState.UNPAID);
            pay.execute();
            expect(checkout.getState() == CheckoutState.PAID);
        });
        check("Command: one invoker runs two different requests", () -> {
            TicketCheckout checkout = new TicketCheckout(35);
            List<CheckoutCommand> actions = Arrays.asList(
                    new RecordPayment(checkout), new ReleaseVehicle(checkout));
            for (CheckoutCommand action : actions) {
                action.execute();
            }
            expect(checkout.getState() == CheckoutState.CLOSED);
        });
        check("State: unpaid exit and repeated payment are rejected", () -> {
            TicketCheckout checkout = new TicketCheckout(35);
            rejected(checkout::releaseVehicle);
            expect(checkout.getState() == CheckoutState.UNPAID);
            checkout.recordPayment();
            rejected(checkout::recordPayment);
            expect(checkout.getState() == CheckoutState.PAID);
        });
        check("State: closed tickets reject both requests", () -> {
            TicketCheckout checkout = new TicketCheckout(35);
            checkout.recordPayment();
            checkout.releaseVehicle();
            rejected(checkout::recordPayment);
            rejected(checkout::releaseVehicle);
            expect(checkout.getState() == CheckoutState.CLOSED);
        });
        check("Observer: two listeners receive committed changes and the fee", () -> {
            TicketCheckout checkout = new TicketCheckout(35);
            List<CheckoutState> states = new ArrayList<>();
            List<Double> fees = new ArrayList<>();
            checkout.subscribe((state, fee) -> {
                expect(state == checkout.getState());
                states.add(state);
            });
            checkout.subscribe((state, fee) -> fees.add(fee));
            checkout.recordPayment();
            checkout.releaseVehicle();
            expect(states.equals(Arrays.asList(CheckoutState.PAID, CheckoutState.CLOSED)));
            expect(fees.equals(Arrays.asList(35.0, 35.0)));
        });
        check("Observer: rejected requests and removed subscriptions stay silent", () -> {
            TicketCheckout checkout = new TicketCheckout(35);
            List<CheckoutState> states = new ArrayList<>();
            CheckoutListener listener = (state, fee) -> states.add(state);
            checkout.subscribe(listener);
            rejected(checkout::releaseVehicle);
            checkout.recordPayment();
            checkout.unsubscribe(listener);
            checkout.releaseVehicle();
            expect(states.equals(Arrays.asList(CheckoutState.PAID)));
        });
    }

    private static void rejected(Runnable action) {
        try {
            action.run();
        } catch (IllegalStateException expected) {
            return;
        }
        throw new AssertionError("Expected a rejected action");
    }

    private static void expect(boolean condition) {
        if (!condition) {
            throw new AssertionError("Unexpected result");
        }
    }

    private static void check(String name, Runnable test) {
        test.run();
        System.out.println("PASS " + name);
    }
}
