package io.github.antcolony.model;

import io.github.antcolony.exceptions.MapOutOfBoundsException;
import java.util.ArrayList;

public class Ant extends GameElement{
    private static final int ANT_VISUAL_PRIORITY = 10;
    private static final boolean IS_ANT_STACKABLE = true;
    private final int colonyID;
    private int age = 0;
    private final Map map;
    private boolean hasMoved = false;
    public Ant(Location spawnLocation, Map map, int colonyID){
        super(ANT_VISUAL_PRIORITY, spawnLocation, IS_ANT_STACKABLE);
        this.map = map;
        this.colonyID = colonyID;
    }
    /**
     *
     * Validates the movement and returns true if successful and false if unsuccessful.
     */
    public boolean moveInDirection(Direction direction){
        if(hasMoved){
           return false;
        }
        Location destination = new Location(getLocation());
        switch (direction){
            case UP:
                destination.incrementY();
                if(validateMove(destination)){
                    setLocation(destination);
                }
                break;
            case DOWN:
                destination.decrementY();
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
        hasMoved = true;
        return true;
    }

    private boolean validateMove(Location location){
        ArrayList<GameElement> gameElements;
        try {
            gameElements = map.getField(location);
        }catch (MapOutOfBoundsException e){
            return false;
        }

        if(!gameElements.isEmpty()){
            return gameElements.get(0).isStackable();
        }
        return true;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getColonyID() {
        return colonyID;
    }

    public void resetHasMoved(){
        hasMoved = false;
    }
}
