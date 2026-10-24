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

            PricingPolicy policy;
            switch (scanner.nextLine().trim()) {
                case "1":
                    policy = new CarPricing();
                    break;
                case "2":
                    policy = new MotorcyclePricing();
                    break;
                case "3":
                    policy = new TruckPricing();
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
                ParkingService service = new ParkingService(policy);
                System.out.printf(Locale.ROOT, "Parking fee: %.2f MDL%n", service.calculateFee(hours));
            } catch (NumberFormatException e) {
                System.out.println("Invalid duration. Enter a number such as 2 or 1.5.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
