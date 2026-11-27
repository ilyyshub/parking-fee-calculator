package patterns;

import domain.PricingPolicy;

public final class ChargingPricing extends PricingDecorator {
    public ChargingPricing(PricingPolicy wrapped) {
        super(wrapped);
    }

    @Override
    public double calculateFee(double hours) {
        return wrapped.calculateFee(hours) + 10;
    }
}
