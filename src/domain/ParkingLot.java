package domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ParkingLot {
    private final List<ParkingTicket> tickets = new ArrayList<>();

    private ParkingLot() {
    }

    // Initialized once, when getInstance() first accesses the holder.
    private static class InstanceHolder {
        private static final ParkingLot INSTANCE = new ParkingLot();
    }

    public static ParkingLot getInstance() {
        return InstanceHolder.INSTANCE;
    }

    public synchronized void registerTicket(ParkingTicket ticket) {
        tickets.add(Objects.requireNonNull(ticket, "Ticket must not be null."));
    }

    public synchronized int getTicketCount() {
        return tickets.size();
    }

    public synchronized List<ParkingTicket> getTickets() {
        return Collections.unmodifiableList(new ArrayList<>(tickets));
    }
}
