package domain;

public class MotorcyclePricing implements PricingPolicy {
    @Override
    public double calculateFee(double hours) {
        return hours * 5;
    }
}
