package patterns;

import domain.ParkingOperations;

import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class ParkingAccessProxy implements ParkingOperations {
    private final ParkingOperations realService;
    private final BooleanSupplier canRegister;

    public ParkingAccessProxy(ParkingOperations realService, BooleanSupplier canRegister) {
        this.realService = Objects.requireNonNull(realService);
        this.canRegister = Objects.requireNonNull(canRegister);
    }

    @Override
    public double park(double hours) {
        if (!canRegister.getAsBoolean()) {
            throw new SecurityException("Access denied: only staff can register parking.");
        }
        return realService.park(hours);
    }
}
