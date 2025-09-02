package io.github.antcolony.model;

public class Pheromone extends GameElement{
    private static final boolean IS_PHEROMONE_STACKABLE = true;
    private final int pheromoneTraceId;
    private final int colonyID;
    public static final int INITIAL_INTENSITY = 200;
    public static final int DILUTION_RATE = 1;
    private int currentIntensity;

    public Pheromone(Location spawnLocation, int pheromoneTraceId, int colonyID) {
        super(spawnLocation, IS_PHEROMONE_STACKABLE);
        this.pheromoneTraceId = pheromoneTraceId;
        this.colonyID = colonyID;
        this.currentIntensity = INITIAL_INTENSITY;
    }

    /**
     * decreases a pheromones itensity
     * */
    public void dilute(){
        currentIntensity = currentIntensity - DILUTION_RATE;
    }

    protected void resetIntensity(){
        currentIntensity = INITIAL_INTENSITY;
    }

    public int getPheromoneTraceId(){
        return pheromoneTraceId;
    }
    public int getCurrentIntensity(){
        return currentIntensity;
    }

    public int getColonyID() {
        return colonyID;
    }
}
