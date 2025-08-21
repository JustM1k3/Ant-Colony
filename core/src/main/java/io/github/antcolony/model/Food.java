package io.github.antcolony.model;

public class Food extends GameElement{
    public static final int MAX_FOOD_STACK_SIZE = 200;
    private static final int FOOD_VISUAL_PRIORITY = 10;
    private static final boolean IS_FOOD_STACKABLE = false;
    public static final int FOOD_ROT_THRESHOLD = 50;
    public static final int FOOD_ROT_AMOUNT = 5;
    private int age = 0;
    private int foodAmount;

    public Food(Location spawnLocation, int foodAmount) {
        super(FOOD_VISUAL_PRIORITY, spawnLocation, IS_FOOD_STACKABLE);
        this.foodAmount = foodAmount;
    }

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

    private void rot(){
       if(age > FOOD_ROT_THRESHOLD){
           reduceFood(FOOD_ROT_AMOUNT);
       }
    }

    /**
     * @return true if food stash is empty
     * */
    public boolean updateFood(){
        age++;
        rot();
        return foodAmount <= 0;
    }

    public int getFoodAmount(){
        return foodAmount;
    }
}
