package patterns;

import domain.TicketCheckout;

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
