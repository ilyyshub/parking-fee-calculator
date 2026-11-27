package app;

import domain.ParkingLot;
import domain.ParkingOperations;
import domain.ParkingService;
import domain.PricingPolicy;
import patterns.CarParkingSessionCreator;
import patterns.ChargingPricing;
import patterns.CoveredParkingPricing;
import patterns.MotorcycleParkingSessionCreator;
import patterns.ParkingAccessProxy;
import patterns.ParkingFacade;
import patterns.ParkingSessionCreator;
import patterns.TruckParkingSessionCreator;

import java.util.Locale;
import java.util.Scanner;

public class Lab3Main {
    static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("Parking desk");
            System.out.println("1. Staff - register a ticket");
            System.out.println("2. Visitor - check the price");
            boolean isStaff = readChoice(input, 1, 2) == 1;

            ParkingSessionCreator vehicle = chooseVehicle(input);
            double hours = readHours(input);
            ParkingService basePrice = vehicle.createParkingService();
            PricingPolicy price = chooseExtras(input, basePrice::calculateFee);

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

    private static ParkingSessionCreator chooseVehicle(Scanner input) {
        System.out.println("Which vehicle are you parking?");
        System.out.println("1. Car - 10 MDL per hour");
        System.out.println("2. Motorcycle - 5 MDL per hour");
        System.out.println("3. Truck - 20 MDL per hour");

        int choice = readChoice(input, 1, 3);
        switch (choice) {
            case 1:
                return new CarParkingSessionCreator();
            case 2:
                return new MotorcycleParkingSessionCreator();
            default:
                return new TruckParkingSessionCreator();
        }
    }

    private static double readHours(Scanner input) {
        while (true) {
            System.out.print("How many hours will you park? ");
            String answer = readLine(input);
            try {
                double hours = Double.parseDouble(answer);
                if (Double.isFinite(hours) && hours > 0) {
                    return hours;
                }
            } catch (NumberFormatException ignored) {
                // The same prompt covers both non-numeric and invalid durations.
            }
            System.out.println("Enter a positive number of hours, such as 2 or 1.5.");
        }
    }

    private static PricingPolicy chooseExtras(Scanner input, PricingPolicy price) {
        System.out.println("Would you like any extras? Prices are per visit.");
        System.out.println("0. No extras");
        System.out.println("1. Covered parking (+5 MDL)");
        System.out.println("2. EV charging (+10 MDL)");
        System.out.println("3. Covered parking and EV charging (+15 MDL)");

        int choice = readChoice(input, 0, 3);
        if (choice == 1 || choice == 3) {
            price = new CoveredParkingPricing(price);
        }
        if (choice == 2 || choice == 3) {
            price = new ChargingPricing(price);
        }
        return price;
    }

    private static double registerTicket(String vehicle, double hours,
                                         PricingPolicy price, boolean isStaff) {
        ParkingLot lot = ParkingLot.getInstance();
        ParkingOperations desk = new ParkingFacade(vehicle, price, lot::registerTicket);
        ParkingOperations staffDesk = new ParkingAccessProxy(desk, () -> isStaff);
        return staffDesk.park(hours);
    }

    private static int readChoice(Scanner input, int first, int last) {
        while (true) {
            System.out.print("Enter your choice: ");
            String answer = readLine(input);
            try {
                int choice = Integer.parseInt(answer);
                if (choice >= first && choice <= last) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
                // Show the available range and let the user try again.
            }
            System.out.printf("Please choose a number from %d to %d.%n", first, last);
        }
    }

    private static String readLine(Scanner input) {
        if (!input.hasNextLine()) {
            throw new IllegalArgumentException("Session ended. No ticket was registered.");
        }
        return input.nextLine().trim();
    }

    private static void printTotal(String label, double amount) {
        System.out.printf(Locale.ROOT, "%s: %.2f MDL%n", label, amount);
    }
}
