package app;

import domain.PricingPolicy;
import patterns.CarParkingSessionCreator;
import patterns.ChargingPricing;
import patterns.CoveredParkingPricing;
import patterns.MotorcycleParkingSessionCreator;
import patterns.ParkingSessionCreator;
import patterns.TruckParkingSessionCreator;

import java.util.Scanner;

final class ParkingInput {
    private ParkingInput() {
    }

    static void section(String title) {
        System.out.printf("%n==== %s ====%n", title);
    }

    static ParkingSessionCreator chooseVehicle(Scanner input) {
        section("Vehicle");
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

    static double readHours(Scanner input) {
        while (true) {
            section("Parking time");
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

    static PricingPolicy chooseExtras(Scanner input, PricingPolicy price) {
        section("Extras");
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

    static int readChoice(Scanner input, int first, int last) {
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
            throw new IllegalArgumentException("Session ended.");
        }
        return input.nextLine().trim();
    }

}
