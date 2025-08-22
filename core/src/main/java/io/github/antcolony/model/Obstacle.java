package io.github.antcolony.model;

public class Obstacle extends GameElement{

    private static final boolean IS_OBSTACLE_STACKABLE = false;
    public Obstacle(Location spawnLocation) {
        super(spawnLocation, IS_OBSTACLE_STACKABLE);
    }
}
