package io.github.antcolony.model;

import java.util.Objects;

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

    /**
     * @return the distance of this location to the other
     * */
    public int getDistance(Location other){
        int xDistance = Math.abs(this.getXCoordinate() - other.getXCoordinate());
        int yDistance = Math.abs(this.getYCoordinate() - other.getYCoordinate());
        return xDistance + yDistance - 1;
    }
    @Override
    public String toString(){
        return "(" + xCoordinate + ") | (" + yCoordinate + ")";
    }

    @Override
    public boolean equals(Object o){
        if(this == o) return true;
        if(!(o instanceof Location)) return false;
        Location other = (Location) o;
        return xCoordinate == other.getXCoordinate() && yCoordinate == other.getYCoordinate();
    }

    @Override
    public int hashCode(){
        return Objects.hash(xCoordinate, yCoordinate);
    }

}
