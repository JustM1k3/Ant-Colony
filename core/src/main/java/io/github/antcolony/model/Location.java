package io.github.antcolony.model;

public class Location {
    private int xCoordinate;
    private int yCoordinate;

    public Location(int xCoordinate, int yCoordinate){
        this.xCoordinate = xCoordinate;
        this.yCoordinate = yCoordinate;
    }

    public Location(Location location){
        this.xCoordinate = location.xCoordinate;
        this.yCoordinate = location.getyCoordinate();
    }

    public int getxCoordinate() {
        return xCoordinate;
    }

    public int getyCoordinate() {
        return yCoordinate;
    }

    public void incrementX() {
        this.xCoordinate++;
    }

    public void decrementX() {
        xCoordinate--;
    }

    public void incrementY() {
        yCoordinate++;
    }

    public void decrementY() {
        yCoordinate--;
    }
}
