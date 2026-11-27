package domain;

public class CarPricing implements PricingPolicy {
    @Override
    public double calculateFee(double hours) {
        return hours * 10;
    }
}
