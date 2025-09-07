package io.github.antcolony.model;

public abstract class GameElement {
    private Location location;
    private final boolean stackable;

    public GameElement(Location spawnLocation, boolean isStackable){
        this.location = spawnLocation;
        this.stackable = isStackable;
    }

    public boolean isStackable(){
        return stackable;
    }

    public Location getLocation() {
        return location;
    }

    protected void setLocation(Location location) {
        this.location = location;
    }
}
