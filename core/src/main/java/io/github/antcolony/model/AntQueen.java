package io.github.antcolony.model;
import java.util.*;

/**
 * - The queen must eat to avoid starvation.
 * - She receives a defined amount of “starvation damage” each round.
 * - She needs 20 “food” to lay an egg.
 * */
public class AntQueen {
    private static final int FOOD_PER_EGG = 20;
    private static final int QUEEN_MAX_HP = 200;
    private static final int DAMAGE_PER_ROUND = 1;
    private int health;

    private final AntHill antHill;
    public AntQueen(AntHill antHill){
        this.antHill = antHill;
    }

    public int eat(int amount){
        int foodUsed = antHill.useFood(amount);
        if((health + foodUsed) >= QUEEN_MAX_HP){
            health = QUEEN_MAX_HP;
        }else{
            health += foodUsed;
        }
        return foodUsed;
    }

    private void starve(){
        health -= DAMAGE_PER_ROUND;
    }

    public void produceEggs(int eggAmount){
        int producedEggs = eggAmount;
        if((eggAmount * FOOD_PER_EGG) >= antHill.getFoodStore()){
            antHill.useFood(eggAmount*FOOD_PER_EGG);
        }else{
            producedEggs = antHill.getFoodStore()/FOOD_PER_EGG;
            antHill.useFood(producedEggs*FOOD_PER_EGG);
        }
        while(producedEggs != 0){
            antHill.getEggs().add(new Egg());
            producedEggs--;
        }
    }
}
