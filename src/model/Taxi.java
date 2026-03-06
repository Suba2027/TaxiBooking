package model;

public class Taxi {
    private int id;
    private String currentPoint;
    private boolean isFree;
    private double totalEarnings;

    public Taxi(int id, String currentPoint) {
        this.id = id;
        this.currentPoint = currentPoint;
        this.isFree = true;
        this.totalEarnings = 0;
    }

    // Getters & Setters
    public int getId()                        { return id; }
    public String getCurrentPoint()           { return currentPoint; }
    public void setCurrentPoint(String point) { this.currentPoint = point; }
    public boolean isFree()                   { return isFree; }
    public void setFree(boolean free)         { this.isFree = free; }
    public double getTotalEarnings()          { return totalEarnings; }
    public void addEarnings(double amount)    { this.totalEarnings += amount; }

    @Override
    public String toString() {
        return String.format("Taxi-%d [Location: %s, Free: %s, Earnings: Rs.%.0f]",
                id, currentPoint, isFree, totalEarnings);
    }
}