package io.github.antcolony.model;

public class Pheromone extends GameElement{
    private static final boolean IS_PHEROMONE_STACKABLE = true;
    private static final int PHEROMONE_VISUAL_PRIORITY = 10;
    private final int pheromoneTraceId;
    public Pheromone(Location spawnLocation, int pheromoneTraceId) {
        super(PHEROMONE_VISUAL_PRIORITY, spawnLocation, IS_PHEROMONE_STACKABLE);
        this.pheromoneTraceId = pheromoneTraceId;
    }
}
