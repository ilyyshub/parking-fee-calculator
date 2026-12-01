package domain;

public enum CheckoutState {
    UNPAID {
        @Override
        CheckoutState pay() {
            return PAID;
        }

        @Override
        CheckoutState exit() {
            throw new IllegalStateException("Record payment before releasing the vehicle.");
        }
    },
    PAID {
        @Override
        CheckoutState pay() {
            throw new IllegalStateException("Payment has already been recorded.");
        }

        @Override
        CheckoutState exit() {
            return CLOSED;
        }
    },
    CLOSED {
        @Override
        CheckoutState pay() {
            throw new IllegalStateException("This ticket is closed.");
        }

        @Override
        CheckoutState exit() {
            throw new IllegalStateException("This ticket is closed.");
        }
    };

    abstract CheckoutState pay();
    abstract CheckoutState exit();
}
