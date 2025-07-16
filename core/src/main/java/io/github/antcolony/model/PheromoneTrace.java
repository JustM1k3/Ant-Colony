package io.github.antcolony.model;

import java.util.List;

public class PheromoneTrace {
    private List<Pheromone> pheromones;
    private int traceId;

    public PheromoneTrace(int traceId){
        this.traceId = traceId;
    }
    public void addPheromoneToTrace(Pheromone pheromone){
        pheromones.add(pheromone);
    }
}
