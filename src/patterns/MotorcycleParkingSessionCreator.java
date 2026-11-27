package patterns;

import domain.MotorcyclePricing;
import domain.PricingPolicy;

public class MotorcycleParkingSessionCreator extends ParkingSessionCreator {
    @Override
    protected PricingPolicy createPricingPolicy() {
        return new MotorcyclePricing();
    }

    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }
}
