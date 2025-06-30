package io.github.antcolony.model;

import io.github.antcolony.exceptions.MapOutOfBoundsException;
import java.util.ArrayList;

public class Ant extends GameElement{
    private static final int ANT_VISUAL_PRIORITY = 10;
    private static final boolean IS_ANT_STACKABLE = true;
    private static final int MAX_CARRY_CAPACITY = 20;
    private final int colonyID;
    private int age = 0;
    private final Map map;
    private boolean hasMoved = false;
    private Direction lastMove = Direction.UP;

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
                break;
            case DOWN:
                destination.decrementY();
                break;
            case LEFT:
                destination.decrementX();
                break;
            case RIGHT:
                destination.incrementX();
                break;
            default:
                return false;
        }

        if(validateMove(destination)){
            hasMoved = true;
            lastMove = direction;
            setLocation(destination);
            return true;
        }else{
            return false;
        }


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

    public Direction getLastMove() {
        return lastMove;
    }
}
