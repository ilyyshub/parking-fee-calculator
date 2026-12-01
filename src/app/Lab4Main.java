package app;

import domain.CheckoutState;
import domain.ParkingLot;
import domain.ParkingOperations;
import domain.ParkingService;
import domain.PricingPolicy;
import domain.TicketCheckout;
import patterns.CheckoutCommand;
import patterns.ParkingFacade;
import patterns.ParkingSessionCreator;
import patterns.RecordPayment;
import patterns.ReleaseVehicle;
import java.util.Locale;
import java.util.Scanner;

public class Lab4Main {
    static void main(String[] args) {
        try (Scanner input = new Scanner(System.in)) {
            ParkingInput.section("Staff checkout");
            ParkingSessionCreator vehicle = ParkingInput.chooseVehicle(input);
            double hours = ParkingInput.readHours(input);
            ParkingService basePrice = vehicle.createParkingService();
            PricingPolicy price = ParkingInput.chooseExtras(input, basePrice::calculateFee);

            ParkingLot lot = ParkingLot.getInstance();
            ParkingOperations desk = new ParkingFacade(vehicle.getVehicleType(), price, lot::registerTicket);
            double fee = desk.park(hours);
            ParkingInput.section("Ticket");
            System.out.printf(Locale.ROOT, "Ticket registered. Amount due: %.2f MDL%n", fee);

            TicketCheckout checkout = new TicketCheckout(fee);
            checkout.subscribe(new CheckoutReceipt());
            handleCheckout(input, checkout);
        } catch (IllegalArgumentException error) {
            System.out.println(error.getMessage());
        }
    }

    private static void handleCheckout(Scanner input, TicketCheckout checkout) {
        CheckoutCommand payment = new RecordPayment(checkout);
        CheckoutCommand exit = new ReleaseVehicle(checkout);
        while (checkout.getState() != CheckoutState.CLOSED) {
            ParkingInput.section("Next action");
            System.out.println("1. Record payment");
            System.out.println("2. Release vehicle");
            System.out.println("0. Finish session");
            int choice = ParkingInput.readChoice(input, 0, 2);
            if (choice == 0) {
                return;
            }

            CheckoutCommand selected = payment;
            if (choice == 2) {
                selected = exit;
            }
            try {
                ParkingInput.section("Result");
                selected.execute();
            } catch (IllegalStateException error) {
                System.out.println(error.getMessage());
            }
        }
    }
}
