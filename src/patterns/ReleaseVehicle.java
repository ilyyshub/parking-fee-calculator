package patterns;

import domain.TicketCheckout;

public final class ReleaseVehicle implements CheckoutCommand {
    private final TicketCheckout checkout;

    public ReleaseVehicle(TicketCheckout checkout) {
        this.checkout = checkout;
    }

    @Override
    public void execute() {
        checkout.releaseVehicle();
    }
}
