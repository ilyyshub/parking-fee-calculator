package patterns;

import domain.CheckoutState;

public interface CheckoutListener {
    void onChange(CheckoutState state, double fee);
}
