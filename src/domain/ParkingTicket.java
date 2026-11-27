package domain;

public final class ParkingTicket {
    private final String vehicleType;
    private final double hours;
    private final String licensePlate;
    private final String parkingZone;

    private ParkingTicket(Builder builder) {
        if (builder.vehicleType == null || builder.vehicleType.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle type is required.");
        }
        if (!Double.isFinite(builder.hours) || builder.hours <= 0) {
            throw new IllegalArgumentException("Parking hours must be a positive, finite number.");
        }
        if (builder.licensePlate == null || builder.parkingZone == null) {
            throw new IllegalArgumentException("Optional ticket details must not be null.");
        }
        vehicleType = builder.vehicleType.trim();
        hours = builder.hours;
        licensePlate = builder.licensePlate.trim();
        parkingZone = builder.parkingZone.trim();
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public double getHours() {
        return hours;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public String getParkingZone() {
        return parkingZone;
    }

    public static final class Builder {
        private String vehicleType;
        private double hours;
        private String licensePlate = "";
        private String parkingZone = "";

        private Builder() {
        }

        public Builder vehicleType(String vehicleType) {
            this.vehicleType = vehicleType;
            return this;
        }

        public Builder hours(double hours) {
            this.hours = hours;
            return this;
        }

        public Builder licensePlate(String licensePlate) {
            this.licensePlate = licensePlate;
            return this;
        }

        public Builder parkingZone(String parkingZone) {
            this.parkingZone = parkingZone;
            return this;
        }

        public ParkingTicket build() {
            return new ParkingTicket(this);
        }
    }
}
