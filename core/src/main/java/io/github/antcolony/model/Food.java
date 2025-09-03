package io.github.antcolony.model;

public class Food extends GameElement{
    public static final int MAX_FOOD_STACK_SIZE = 200;
    private static final boolean IS_FOOD_STACKABLE = false;
    private int foodAmount;

    public Food(Location spawnLocation, int foodAmount) {
        super(spawnLocation, IS_FOOD_STACKABLE);
        this.foodAmount = foodAmount;
    }

    /**
     * reduces the amount of food in this field
     * */
    public int reduceFood(int amount){
        if(amount <= foodAmount){
            foodAmount -= amount;
            return amount;
        }else{
            int taken = foodAmount;
            foodAmount = 0;
            return taken;
        }
    }

    public int getFoodAmount(){
        return foodAmount;
    }
}
