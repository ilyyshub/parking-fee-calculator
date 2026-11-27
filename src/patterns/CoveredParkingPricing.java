package patterns;

import domain.PricingPolicy;

public final class CoveredParkingPricing extends PricingDecorator {
    public CoveredParkingPricing(PricingPolicy wrapped) {
        super(wrapped);
    }

    @Override
    public double calculateFee(double hours) {
        return wrapped.calculateFee(hours) + 5;
    }
}
