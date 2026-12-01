package domain;

import patterns.CheckoutListener;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.Objects;

public final class TicketCheckout {
    private final double fee;
    private CheckoutState state = CheckoutState.UNPAID;
    private final Set<CheckoutListener> listeners = new LinkedHashSet<>();

    public TicketCheckout(double fee) {
        if (!Double.isFinite(fee) || fee < 0) {
            throw new IllegalArgumentException("The fee must be finite and nonnegative.");
        }
        this.fee = fee;
    }

    public CheckoutState getState() {
        return state;
    }

    public void subscribe(CheckoutListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void unsubscribe(CheckoutListener listener) {
        listeners.remove(listener);
    }

    public void recordPayment() {
        changeTo(state.pay());
    }

    public void releaseVehicle() {
        changeTo(state.exit());
    }

    private void changeTo(CheckoutState next) {
        state = next;
        for (CheckoutListener listener : new ArrayList<>(listeners)) {
            listener.onChange(next, fee);
        }
    }
}
