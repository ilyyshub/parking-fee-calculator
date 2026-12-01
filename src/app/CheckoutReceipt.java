package app;

import domain.CheckoutState;
import patterns.CheckoutListener;
import java.util.Locale;

final class CheckoutReceipt implements CheckoutListener {
    @Override
    public void onChange(CheckoutState state, double fee) {
        if (state == CheckoutState.PAID) {
            System.out.printf(Locale.ROOT, "Payment recorded: %.2f MDL.%n", fee);
        } else if (state == CheckoutState.CLOSED) {
            System.out.println("Vehicle released. Ticket closed.");
        }
    }
}
