package app;

import domain.ParkingLot;
import domain.ParkingService;
import domain.ParkingTicket;
import patterns.CarParkingSessionCreator;
import patterns.MotorcycleParkingSessionCreator;
import patterns.ParkingSessionCreator;
import patterns.TruckParkingSessionCreator;

import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Parking Fee Calculator");
            System.out.println("1. Car - 10 MDL/hour");
            System.out.println("2. Motorcycle - 5 MDL/hour");
            System.out.println("3. Truck - 20 MDL/hour");
            System.out.print("Choose a vehicle (1-3): ");
            if (!scanner.hasNextLine()) {
                return;
            }

            ParkingSessionCreator creator;
            switch (scanner.nextLine().trim()) {
                case "1":
                    creator = new CarParkingSessionCreator();
                    break;
                case "2":
                    creator = new MotorcycleParkingSessionCreator();
                    break;
                case "3":
                    creator = new TruckParkingSessionCreator();
                    break;
                default:
                    System.out.println("Invalid vehicle choice. Please run again and choose 1, 2, or 3.");
                    return;
            }

            System.out.print("Parking hours (for example, 2 or 1.5): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            try {
                double hours = Double.parseDouble(scanner.nextLine().trim());
                ParkingTicket ticket = ParkingTicket.builder()
                        .vehicleType(creator.getVehicleType())
                        .hours(hours)
                        .build();
                ParkingService service = creator.createParkingService();
                double fee = service.calculateFee(ticket.getHours());

                ParkingLot parkingLot = ParkingLot.getInstance();
                parkingLot.registerTicket(ticket);

                System.out.printf(Locale.ROOT, "Parking fee: %.2f MDL%n", fee);
                System.out.printf("Registered tickets: %d%n", parkingLot.getTicketCount());
            } catch (NumberFormatException e) {
                System.out.println("Invalid duration. Enter a number such as 2 or 1.5.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
