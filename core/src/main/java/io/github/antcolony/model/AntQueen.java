package io.github.antcolony.model;

import io.github.antcolony.controller.Settings;
/**
 * - The queen must eat to avoid starvation.
 * - She receives a defined amount of “starvation damage” each round based on the difficulty.
 * - She needs 20 “food” to lay an egg.
 * */
public class AntQueen {
    private boolean alive = true;
    private static final int FOOD_PER_EGG = Settings.getAntQueenFoodPerEgg();
    public static final int QUEEN_MAX_HP = Settings.getQueenMaxHP();
    private static final int DAMAGE_PER_ROUND = Settings.getQueenDamagePerRound();
    private int health = QUEEN_MAX_HP;
    private final AntHill antHill;
    public AntQueen(AntHill antHill){
        this.antHill = antHill;
    }


    /**
     * By eating, the queen regenerates health. This is necessary to keep the queen alive.
     *
     * @param amount The amount of food the Queen should consume in this round
     * @return The actual amount of food that the queen has eaten. (If there was less than the specified amount in the anthill,
     * the queen will only eat the amount available in the anthill.)
     * */
    public int eat(int amount){
        if(!alive){return 0;}
        int foodUsed = antHill.useFood(amount);
        if((health + foodUsed) >= QUEEN_MAX_HP){
            health = QUEEN_MAX_HP;
        }else{
            health += foodUsed;
        }
        return foodUsed;
    }

    /**
     * each round the antQueen takes damage
     * */
    protected void starve(){
        health -= DAMAGE_PER_ROUND;
        if(health <= 0){
            alive = false;
        }
    }

    /**
     * In order to produce eggs, the queen requires a certain amount of food per egg. If there is not enough food available to
     * produce the specified number of eggs, the queen will only produce the maximum possible number of eggs.
     *
     * @param eggAmount The number of eggs that the queen should “produce” in this round
     * */
    public int produceEggs(int eggAmount){
        if(!alive) {return 0;}
        int producedEggs = eggAmount;
        if ((eggAmount * FOOD_PER_EGG) <= antHill.getFoodStore()) {
            antHill.useFood(eggAmount * FOOD_PER_EGG);
        } else {
            producedEggs = antHill.getFoodStore() / FOOD_PER_EGG;
            antHill.useFood(producedEggs * FOOD_PER_EGG);
        }
        for (int i = 0; i < producedEggs; i++) {
            antHill.getEggs().add(new Egg());
        }
        return producedEggs;
    }

    public int getHealth() {
        return health;
    }
    public int getFoodInHill(){
        return antHill.getFoodStore();
    }
}
