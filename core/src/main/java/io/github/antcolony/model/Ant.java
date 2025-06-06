package io.github.antcolony.model;

import io.github.antcolony.exceptions.MapOutOfBoundsException;
import java.util.ArrayList;

public class Ant extends GameElement{
    private static final int ANT_VISUAL_PRIORITY = 10;
    private static final boolean IS_ANT_STACKABLE = true;
    private int age = 0;
    private final Map map;
    public Ant(Location spawnLocation, Map map){
        super(ANT_VISUAL_PRIORITY, spawnLocation, IS_ANT_STACKABLE);
        this.map = map;
    }

    public boolean moveInDirection(Direction direction){
        Location destination = getLocation();
        switch (direction){
            case UP:
                destination.decrementY();
                if(validateMove(destination)){
                    setLocation(destination);
                }
                break;
            case DOWN:
                destination.incrementY();
                if(validateMove(destination)){
                    setLocation(destination);
                }
                break;
            case LEFT:
                destination.decrementX();
                if(validateMove(destination)){
                    setLocation(destination);
                }
                break;
            case RIGHT:
                destination.incrementX();
                if(validateMove(destination)){
                    setLocation(destination);
                }
                break;
            default:
                return false;
        }
        return true;
    }

    private boolean validateMove(Location location){
        ArrayList<GameElement> gameElements;
        try {
            gameElements = map.getField(location);
        }catch (MapOutOfBoundsException e){
            return false;
        }

        return gameElements.get(0).isStackable();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
}
