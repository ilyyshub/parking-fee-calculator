package domain;

public class ParkingService {
    private final PricingPolicy pricingPolicy;

    public ParkingService(PricingPolicy pricingPolicy) {
        this.pricingPolicy = pricingPolicy;
    }

    public double calculateFee(double hours) {
        if (!Double.isFinite(hours) || hours <= 0) {
            throw new IllegalArgumentException("Parking hours must be a positive, finite number.");
        }
        double fee = pricingPolicy.calculateFee(hours);
        if (!Double.isFinite(fee)) {
            throw new IllegalArgumentException("Parking hours are too large.");
        }
        return fee;
    }
}
