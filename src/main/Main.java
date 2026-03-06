package main;
import java.util.*;
import service.*;
import model.*;
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // --- Initial Setup ---
        List<String> points = Arrays.asList("A", "B", "C", "D", "E", "F");

        System.out.println("------------------------------------");
        System.out.println("|    CALL TAXI BOOKING SYSTEM      |");
        System.out.println("------------------------------------");
        System.out.println("Points : A - B - C - D - E - F (15km apart)");
        System.out.println("Fare   : Rs.100 for first 5km, Rs.10/km after");
        System.out.println();

        System.out.print("Enter number of taxis: ");
        int numberOfTaxis = Integer.parseInt(scanner.nextLine().trim());

        FareService    fareService    = new FareService();
        TaxiService    taxiService    = new TaxiService(numberOfTaxis, points, fareService);
        BookingService bookingService = new BookingService(taxiService, fareService, points);

        System.out.println("\n" + numberOfTaxis + " taxi(s) initialized at point A.");
        System.out.println("--------------------------------------");

        // --- Interactive Menu ---
        int customerCounter = 1;
        boolean running = true;

        while (running) {
            System.out.println("\nMENU:");
            System.out.println("  1. Book a Taxi");
            System.out.println("  2. View All Bookings");
            System.out.println("  3. View Taxi Status");
            System.out.println("  4. Exit");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    // --- Book a Taxi ---
                    System.out.println("\n--- New Booking (Customer-" + customerCounter + ") ---");

                    String pickup = "";
                    while (!points.contains(pickup)) {
                        System.out.print("Pickup point (A/B/C/D/E/F): ");
                        pickup = scanner.nextLine().trim().toUpperCase();
                        if (!points.contains(pickup))
                            System.out.println("  Invalid point. Please enter A, B, C, D, E, or F.");
                    }

                    String drop = "";
                    while (!points.contains(drop) || drop.equals(pickup)) {
                        System.out.print("Drop point   (A/B/C/D/E/F): ");
                        drop = scanner.nextLine().trim().toUpperCase();
                        if (!points.contains(drop))
                            System.out.println("  Invalid point. Please enter A, B, C, D, E, or F.");
                        else if (drop.equals(pickup))
                            System.out.println("  Drop point must be different from pickup.");
                    }

                    int bookingTime = -1;
                    while (bookingTime < 0 || bookingTime > 23) {
                        System.out.print("Booking time (0–23 hrs): ");
                        try {
                            bookingTime = Integer.parseInt(scanner.nextLine().trim());
                            if (bookingTime < 0 || bookingTime > 23)
                                System.out.println("  Please enter a valid hour between 0 and 23.");
                        } catch (NumberFormatException e) {
                            System.out.println("  Invalid input. Enter a number.");
                            bookingTime = -1;
                        }
                    }

                    Booking booking = bookingService.book(customerCounter, pickup, drop, bookingTime);
                    System.out.println("\nResult → " + booking);
                    customerCounter++;
                    break;

                case "2":
                    bookingService.printAllBookings();
                    break;

                case "3":
                    bookingService.printTaxiStatus();
                    break;

                case "4":
                    System.out.println("\n--- Final Summary ---");
                    bookingService.printAllBookings();
                    bookingService.printTaxiStatus();
                    System.out.println("\nThank you for using Call Taxi Booking System. Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Please choose 1, 2, 3, or 4.");
            }
        }

        scanner.close();
    }
}
