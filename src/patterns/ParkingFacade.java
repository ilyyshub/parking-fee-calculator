package patterns;

import domain.ParkingOperations;
import domain.ParkingService;
import domain.ParkingTicket;
import domain.PricingPolicy;

import java.util.Objects;
import java.util.function.Consumer;

public final class ParkingFacade implements ParkingOperations {
    private final String vehicleType;
    private final PricingPolicy pricing;
    private final Consumer<ParkingTicket> registry;

    public ParkingFacade(String vehicleType, PricingPolicy pricing,
                         Consumer<ParkingTicket> registry) {
        this.vehicleType = vehicleType;
        this.pricing = Objects.requireNonNull(pricing);
        this.registry = Objects.requireNonNull(registry);
    }

    @Override
    public double park(double hours) {
        ParkingTicket ticket = ParkingTicket.builder()
                .vehicleType(vehicleType).hours(hours).build();
        // Reuse the original validation and overflow checks after all extras.
        double fee = new ParkingService(pricing).calculateFee(ticket.getHours());
        registry.accept(ticket);
        return fee;
    }
}
