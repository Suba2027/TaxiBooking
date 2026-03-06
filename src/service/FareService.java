package service;
import java.util.*;
public class FareService {
    private static final double MIN_FARE           = 100.0;
    private static final int    MIN_FARE_KM        = 5;
    private static final double EXTRA_RATE_PER_KM  = 10.0;
    private static final int    KM_PER_POINT       = 15;

    /**
     * Calculate fare from pickup to drop (customer is charged only this segment).
     */
    public double calculateFare(String pickup, String drop, List<String> points) {
        int pickupIndex = points.indexOf(pickup);
        int dropIndex   = points.indexOf(drop);
        int distance    = Math.abs(dropIndex - pickupIndex) * KM_PER_POINT;

        if (distance <= MIN_FARE_KM) {
            return MIN_FARE;
        }
        return MIN_FARE + (distance - MIN_FARE_KM) * EXTRA_RATE_PER_KM;
    }

    /**
     * Returns distance (in km) between two points.
     */
    public int getDistance(String from, String to, List<String> points) {
        return Math.abs(points.indexOf(from) - points.indexOf(to)) * KM_PER_POINT;
    }

    /**
     * Returns travel time (in hours) between two points.
     * 15km = 60 mins = 1 hour
     */
    public int getTravelTime(String from, String to, List<String> points) {
        return Math.abs(points.indexOf(from) - points.indexOf(to));
    }
}
