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
        this.yCoordinate = location.getYCoordinate();
    }

    public int getXCoordinate() {
        return xCoordinate;
    }

    public int getYCoordinate() {
        return yCoordinate;
    }

    protected void incrementX() {
        this.xCoordinate++;
    }

    protected void decrementX() {
        xCoordinate--;
    }

    protected void incrementY() {
        yCoordinate++;
    }

    protected void decrementY() {
        yCoordinate--;
    }
    protected void setXCoordinate(int xCoordinate) {
        this.xCoordinate = xCoordinate;
    }

    protected void setYCoordinate(int yCoordinate) {
        this.yCoordinate = yCoordinate;
    }

    public String toString(){
        return "(" + xCoordinate + ") | (" + yCoordinate + ")";
    }
}
