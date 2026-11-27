package domain;

public class TruckPricing implements PricingPolicy {
    @Override
    public double calculateFee(double hours) {
        return hours * 20;
    }
}
