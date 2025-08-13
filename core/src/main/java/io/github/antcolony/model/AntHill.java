package io.github.antcolony.model;

import java.util.*;

public class AntHill extends GameElement{
    private final static boolean IS_ANTHILL_STACKABLE = false;
    private final static int ANTHILL_VISUAL_PRIORITY = 100;
    private final static int FOOD_START_AMOUNT = 100;
    private final int colonyID;
    private int foodStore;
    private final List<Egg> eggs = new LinkedList<>();
    private final AntQueen queen = new AntQueen(this);
    private final Map map;



    public AntHill(Location spawnLocation, int colonyID, Map map) {
        super(ANTHILL_VISUAL_PRIORITY, spawnLocation, IS_ANTHILL_STACKABLE);
        this.colonyID = colonyID;
        this.map = map;
        this.foodStore = FOOD_START_AMOUNT;
    }

    protected void depositFood(int amount){
        foodStore+=amount;
    }

    protected int useFood(int amount){
        if(foodStore - amount > 0){
            foodStore -= amount;
            return amount;
        }
        int takeOut = foodStore;
        foodStore = 0;
        return takeOut;
    }

    //TODO ants können in obstacle spawnen
    public Location getRandomSpawnLocation(){
        Location spawnLocation = new Location(this.getLocation());
        Random rdm = new Random();
        int xOffset = rdm.nextInt(-1,2);
        int yOffset = rdm.nextInt(-1,2);
        if(xOffset == 0 && yOffset == 0){
            if(rdm.nextInt(2)==0){
               xOffset = 1;
            }else{
                yOffset = 1;
            }
        }
        spawnLocation.setXCoordinate(spawnLocation.getXCoordinate() + xOffset);
        spawnLocation.setYCoordinate(spawnLocation.getYCoordinate() + yOffset);
        return spawnLocation;
    }

    public List<Ant> update(){
        List<Ant> hatchedAnts = new ArrayList<>();
        Iterator<Egg> eggIterator = eggs.iterator();
        while (eggIterator.hasNext()){
            Egg currentEgg = eggIterator.next();
            if(currentEgg.hatch()){
                Ant hatchedAnt = new Ant(getRandomSpawnLocation(), map, colonyID);
                hatchedAnts.add(hatchedAnt);
                eggIterator.remove();
            }
        }
        return hatchedAnts;
    }

    public int getFoodStore(){
        return foodStore;
    }

    public List<Egg> getEggs() {
        return eggs;
    }
}
