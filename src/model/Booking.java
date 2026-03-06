package model;

public class Booking {
    private static int counter = 1;

    private int bookingId;
    private int customerId;
    private String pickupPoint;
    private String dropPoint;
    private int bookingTime;        // in hours (absolute)
    private int releaseTime;        // when taxi becomes free again
    private Taxi assignedTaxi;
    private double fare;
    private String status;          // CONFIRMED / REJECTED

    public Booking(int customerId, String pickupPoint, String dropPoint, int bookingTime) {
        this.bookingId    = counter++;
        this.customerId   = customerId;
        this.pickupPoint  = pickupPoint;
        this.dropPoint    = dropPoint;
        this.bookingTime  = bookingTime;
        this.status       = "REJECTED";
    }

    // Getters & Setters
    public int getBookingId()                    { return bookingId; }
    public int getCustomerId()                   { return customerId; }
    public String getPickupPoint()               { return pickupPoint; }
    public String getDropPoint()                 { return dropPoint; }
    public int getBookingTime()                  { return bookingTime; }
    public int getReleaseTime()                  { return releaseTime; }
    public void setReleaseTime(int time)         { this.releaseTime = time; }
    public Taxi getAssignedTaxi()                { return assignedTaxi; }
    public void setAssignedTaxi(Taxi taxi)       { this.assignedTaxi = taxi; }
    public double getFare()                      { return fare; }
    public void setFare(double fare)             { this.fare = fare; }
    public String getStatus()                    { return status; }
    public void setStatus(String status)         { this.status = status; }

    @Override
    public String toString() {
        if ("REJECTED".equals(status)) {
            return String.format("Booking #%d | Customer-%d | %s → %s | Time: %dhr | ❌ REJECTED (No taxi available)",
                    bookingId, customerId, pickupPoint, dropPoint, bookingTime);
        }
        return String.format("Booking #%d | Customer-%d | %s → %s | Time: %dhr | Taxi-%d | Fare: Rs.%.0f | Release: %dhr | ✅ CONFIRMED",
                bookingId, customerId, pickupPoint, dropPoint, bookingTime,
                assignedTaxi.getId(), fare, releaseTime);
    }
}
