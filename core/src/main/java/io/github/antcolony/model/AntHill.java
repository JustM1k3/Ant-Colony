package io.github.antcolony.model;

import io.github.antcolony.controller.Settings;

import java.util.*;

public class AntHill extends GameElement{
    private final static boolean IS_ANTHILL_STACKABLE = false;
    public final static int FOOD_START_AMOUNT = Settings.getAnthillFoodStartAmount();
    private final int colonyID;
    private int foodStore;
    private final List<Egg> eggs = new LinkedList<>();
    private final Map map;
    private final AntQueen antQueen;
    private int totalFoodCollected;
    private int totalAntsHatched;

    public AntHill(Location spawnLocation, int colonyID, Map map) {
        super(spawnLocation, IS_ANTHILL_STACKABLE);
        this.colonyID = colonyID;
        this.map = map;
        this.foodStore = FOOD_START_AMOUNT;
        this.antQueen = new AntQueen(this);
    }

    public void depositFood(int amount){
        foodStore+=amount;
        totalFoodCollected += amount;
    }

    public int useFood(int amount){
        if(foodStore - amount > 0){
            foodStore -= amount;
            return amount;
        }
        int takeOut = foodStore;
        foodStore = 0;
        return takeOut;
    }
    /**
     * @return a random location in which a freshly hatched ant can spawn
     * */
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

    /**
     * updates each egg currently inside the antHill,
     * if an egg hatches it adds a new ant to the list of ants that will be returned
     * @return a list of new ants that will be spawned next round
     * */
    public List<Ant> update(){
        List<Ant> hatchedAnts = new ArrayList<>();
        Iterator<Egg> eggIterator = eggs.iterator();
        while (eggIterator.hasNext()){
            Egg currentEgg = eggIterator.next();
            if(currentEgg.hatch()){
                Ant hatchedAnt = new Ant(getRandomSpawnLocation(), map, colonyID);
                hatchedAnts.add(hatchedAnt);
                eggIterator.remove();
                totalAntsHatched++;
            }
        }
        return hatchedAnts;
    }

    public int getTotalFoodCollected(){
        return totalFoodCollected;
    }

    public int getTotalAntsHatched(){
        return totalAntsHatched;
    }

    public int getFoodStore(){
        return foodStore;
    }

    public AntQueen getAntQueen() {
        return antQueen;
    }

    public int getColonyID() {
        return colonyID;
    }

    public List<Egg> getEggs() {
        return eggs;
    }
}
