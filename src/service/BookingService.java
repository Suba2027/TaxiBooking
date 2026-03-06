package service;
import model.*;
import db.BookingDAO;
import java.util.*;

public class BookingService {
    private TaxiService  taxiService;
    private FareService  fareService;
    private List<String> points;
    private List<Booking> bookingHistory;
    private BookingDAO bookingDAO = new BookingDAO();

    public BookingService(TaxiService taxiService, FareService fareService, List<String> points) {
        this.taxiService    = taxiService;
        this.fareService    = fareService;
        this.points         = points;
        this.bookingHistory = new ArrayList<>();
    }

    /**
     * Main method to book a taxi.
     */
    public Booking book(int customerId, String pickupPoint, String dropPoint, int bookingTime) {
        Booking booking = new Booking(customerId, pickupPoint, dropPoint, bookingTime);

        Taxi bestTaxi = taxiService.findBestTaxi(pickupPoint, bookingTime);

        if (bestTaxi == null) {
            booking.setStatus("REJECTED");
        } else {
            double fare = fareService.calculateFare(pickupPoint, dropPoint, points);

            // Travel time for taxi to reach pickup (from its current location)
            int timeToPickup = fareService.getTravelTime(bestTaxi.getCurrentPoint(), pickupPoint, points);
            int tripDuration = fareService.getTravelTime(pickupPoint, dropPoint, points);
            int releaseTime  = bookingTime + timeToPickup + tripDuration;

            taxiService.assignTaxi(bestTaxi, pickupPoint, dropPoint, bookingTime, fare);

            booking.setAssignedTaxi(bestTaxi);
            booking.setFare(fare);
            booking.setReleaseTime(releaseTime);
            booking.setStatus("CONFIRMED");
        }

        bookingHistory.add(booking);

        if (booking.getAssignedTaxi() != null) {
            bookingDAO.saveTaxi(booking.getAssignedTaxi());
        }
        bookingDAO.saveBooking(booking);

        return booking;
    }

    public List<Booking> getBookingHistory() {
        return bookingHistory;
    }

    public void printAllBookings() {
        System.out.println("\n========== BOOKING HISTORY ==========");
        for (Booking b : bookingHistory) {
            System.out.println(b);
        }
    }

    public void printTaxiStatus() {
        System.out.println("\n========== TAXI STATUS ==========");
        for (Taxi t : taxiService.getAllTaxis()) {
            System.out.println(t);
        }
    }
}
