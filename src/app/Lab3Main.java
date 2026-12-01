package app;

import domain.ParkingLot;
import domain.ParkingOperations;
import domain.ParkingService;
import domain.PricingPolicy;
import patterns.ParkingAccessProxy;
import patterns.ParkingFacade;
import patterns.ParkingSessionCreator;

import java.util.Locale;
import java.util.Scanner;

public class Lab3Main {
    static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("Parking desk");
            System.out.println("1. Staff - register a ticket");
            System.out.println("2. Visitor - check the price");
            boolean isStaff = ParkingInput.readChoice(input, 1, 2) == 1;

            ParkingSessionCreator vehicle = ParkingInput.chooseVehicle(input);
            double hours = ParkingInput.readHours(input);
            ParkingService basePrice = vehicle.createParkingService();
            PricingPolicy price = ParkingInput.chooseExtras(input, basePrice::calculateFee);

            if (isStaff) {
                double total = registerTicket(vehicle.getVehicleType(), hours, price, isStaff);
                System.out.println("Ticket registered.");
                printTotal("Total due", total);
            } else {
                double estimate = new ParkingService(price).calculateFee(hours);
                printTotal("Estimated parking fee", estimate);
                System.out.println("An Staff can register your ticket.");
            }
        } catch (IllegalArgumentException | SecurityException error) {
            System.out.println(error.getMessage());
        }
    }

    private static double registerTicket(String vehicle, double hours,
                                         PricingPolicy price, boolean isStaff) {
        ParkingLot lot = ParkingLot.getInstance();
        ParkingOperations desk = new ParkingFacade(vehicle, price, lot::registerTicket);
        ParkingOperations staffDesk = new ParkingAccessProxy(desk, () -> isStaff);
        return staffDesk.park(hours);
    }

    private static void printTotal(String label, double amount) {
        System.out.printf(Locale.ROOT, "%s: %.2f MDL%n", label, amount);
    }
}
