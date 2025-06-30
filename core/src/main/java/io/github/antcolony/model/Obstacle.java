package io.github.antcolony.model;

public class Obstacle extends GameElement{

    private static final int FOOD_VISUAL_PRIORITY = 10;
    private static final boolean IS_OBSTACLE_STACKABLE = false;
    public Obstacle(Location spawnLocation) {
        super(FOOD_VISUAL_PRIORITY, spawnLocation, IS_OBSTACLE_STACKABLE);
    }
}
