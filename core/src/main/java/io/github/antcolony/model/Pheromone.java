package io.github.antcolony.model;

public class Pheromone extends GameElement{
    private static final boolean IS_PHEROMONE_STACKABLE = true;
    private static final int PHEROMONE_VISUAL_PRIORITY = 9;
    private final int pheromoneTraceId;
    public static final int INITIAL_INTENSITY = 200;

    public static final int DILUTION_RATE = 1;
    private int currentIntensity;

    public Pheromone(Location spawnLocation, int pheromoneTraceId) {
        super(PHEROMONE_VISUAL_PRIORITY, spawnLocation, IS_PHEROMONE_STACKABLE);
        this.pheromoneTraceId = pheromoneTraceId;
        this.currentIntensity = INITIAL_INTENSITY;
    }

    public void dilute(){
        currentIntensity = currentIntensity - DILUTION_RATE;
    }

    public int getPheromoneTraceId(){
        return pheromoneTraceId;
    }
    public int getCurrentIntensity(){
        return currentIntensity;
    }
}
