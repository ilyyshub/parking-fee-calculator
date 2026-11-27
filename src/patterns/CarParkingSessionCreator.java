package patterns;

import domain.CarPricing;
import domain.PricingPolicy;

public class CarParkingSessionCreator extends ParkingSessionCreator {
    @Override
    protected PricingPolicy createPricingPolicy() {
        return new CarPricing();
    }

    @Override
    public String getVehicleType() {
        return "Car";
    }
}
