public class TruckParkingSessionCreator extends ParkingSessionCreator {
    @Override
    protected PricingPolicy createPricingPolicy() {
        return new TruckPricing();
    }

    @Override
    public String getVehicleType() {
        return "Truck";
    }
}
