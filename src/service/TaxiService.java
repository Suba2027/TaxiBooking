package service;
import java.util.*;
import model.*;
public class TaxiService {
    private List<Taxi>   taxis;
    private List<String> points;
    private FareService  fareService;

    // Tracks when each taxi becomes free (for releasing them)
    private Map<Integer, Integer> taxiReleaseTime; // taxiId -> releaseTime

    public TaxiService(int numberOfTaxis, List<String> points, FareService fareService) {
        this.taxis           = new ArrayList<>();
        this.points          = points;
        this.fareService     = fareService;
        this.taxiReleaseTime = new HashMap<>();

        // All taxis start at point A
        for (int i = 1; i <= numberOfTaxis; i++) {
            taxis.add(new Taxi(i, points.get(0)));
        }
    }

    /**
     * Release taxis that should be free by the given booking time.
     */
    public void releaseTaxis(int currentTime) {
        for (Taxi taxi : taxis) {
            if (!taxi.isFree()) {
                int releaseTime = taxiReleaseTime.getOrDefault(taxi.getId(), Integer.MAX_VALUE);
                if (releaseTime <= currentTime) {
                    taxi.setFree(true);
                }
            }
        }
    }

    /**
     * Finds the best available taxi for a given pickup point at a given time.
     * Returns null if no taxi is free.
     */
    public Taxi findBestTaxi(String pickupPoint, int bookingTime) {
        // Step 1: Release taxis that are done by this time
        releaseTaxis(bookingTime);

        List<Taxi> freeTaxis = new ArrayList<>();
        for (Taxi t : taxis) {
            if (t.isFree()) freeTaxis.add(t);
        }

        if (freeTaxis.isEmpty()) return null;

        // Step 2: Find taxis at pickup point
        List<Taxi> atPickup = new ArrayList<>();
        for (Taxi t : freeTaxis) {
            if (t.getCurrentPoint().equals(pickupPoint)) atPickup.add(t);
        }

        if (!atPickup.isEmpty()) {
            return getLowestEarningTaxi(atPickup);
        }

        // Step 3: Find nearest free taxi
        int minDistance = Integer.MAX_VALUE;
        for (Taxi t : freeTaxis) {
            int dist = fareService.getDistance(t.getCurrentPoint(), pickupPoint, points);
            if (dist < minDistance) minDistance = dist;
        }

        List<Taxi> nearestTaxis = new ArrayList<>();
        for (Taxi t : freeTaxis) {
            int dist = fareService.getDistance(t.getCurrentPoint(), pickupPoint, points);
            if (dist == minDistance) nearestTaxis.add(t);
        }

        return getLowestEarningTaxi(nearestTaxis);
    }

    /**
     * From a list of taxis at the same distance, pick the one with lowest earnings.
     */
    private Taxi getLowestEarningTaxi(List<Taxi> candidates) {
        Taxi best = candidates.get(0);
        for (Taxi t : candidates) {
            if (t.getTotalEarnings() < best.getTotalEarnings()) {
                best = t;
            }
        }
        return best;
    }

    /**
     * Assign a taxi to a booking — marks it busy and schedules release.
     */
    public void assignTaxi(Taxi taxi, String pickupPoint, String dropPoint, int bookingTime, double fare) {
        // Travel time from taxi's current location → pickup (taxi moves there, no charge)
        int timeToPickup = fareService.getTravelTime(taxi.getCurrentPoint(), pickupPoint, points);

        // Travel time from pickup → drop
        int tripDuration = fareService.getTravelTime(pickupPoint, dropPoint, points);

        int releaseTime = bookingTime + timeToPickup + tripDuration;

        taxi.setFree(false);
        taxi.setCurrentPoint(dropPoint);     // taxi ends at drop point
        taxi.addEarnings(fare);
        taxiReleaseTime.put(taxi.getId(), releaseTime);
    }

    public List<Taxi> getAllTaxis() {
        return taxis;
    }
}
