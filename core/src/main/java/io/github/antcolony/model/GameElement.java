package io.github.antcolony.model;

public abstract class GameElement {
    private Location location;
    private final int visualPriority;
    private final boolean stackable;

    public GameElement(int visualPriority, Location spawnLocation, boolean isStackable){
        this.visualPriority = visualPriority;
        this.location = spawnLocation;
        this.stackable = isStackable;
    }

    public int getVisualPriority() {
        return visualPriority;
    }

    public boolean isStackable(){
        return stackable;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }
}
