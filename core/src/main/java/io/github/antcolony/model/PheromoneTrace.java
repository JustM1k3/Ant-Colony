package io.github.antcolony.model;

import java.util.LinkedList;
import java.util.List;

public class PheromoneTrace {
    private List<Pheromone> pheromones = new LinkedList<>();
    private int traceId;

    public PheromoneTrace(int traceId){
        this.traceId = traceId;
    }
    public void addPheromoneToTrace(Pheromone pheromone){
        pheromones.add(pheromone);
    }
}
