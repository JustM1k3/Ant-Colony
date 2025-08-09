package io.github.antcolony.model;

import java.util.LinkedList;
import java.util.List;

public class AntHill extends GameElement{
    private final static boolean IS_ANTHILL_STACKABLE = false;
    private final static int ANTHILL_VISUAL_PRIORITY = 100;
    private final int colonyID;
    private int foodStore = 0;
    private final List<Egg> eggs = new LinkedList<>();
    private final AntQueen queen = new AntQueen();
    public AntHill(Location spawnLocation,int colonyID) {
        super(ANTHILL_VISUAL_PRIORITY, spawnLocation, IS_ANTHILL_STACKABLE);
        this.colonyID = colonyID;
    }

    protected void depositFood(int amount){
        foodStore+=amount;
    }

    private void useFood(int amount){
        foodStore-=amount;
    }
}
