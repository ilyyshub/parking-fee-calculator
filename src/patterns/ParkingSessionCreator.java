package patterns;

import domain.ParkingService;
import domain.PricingPolicy;

public abstract class ParkingSessionCreator {
    public final ParkingService createParkingService() {
        // Factory Method: the subclass supplies the concrete pricing policy.
        return new ParkingService(createPricingPolicy());
    }

    protected abstract PricingPolicy createPricingPolicy();

    public abstract String getVehicleType();
}
