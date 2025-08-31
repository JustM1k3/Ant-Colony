package io.github.antcolony.controller;

import io.github.antcolony.exceptions.TraceAlreadyExistsException;
import io.github.antcolony.model.Ant;
import io.github.antcolony.model.AntHill;
import io.github.antcolony.model.AntQueen;
import io.github.antcolony.model.Border;
import io.github.antcolony.model.Direction;
import io.github.antcolony.model.Food;
import io.github.antcolony.model.GameElement;
import io.github.antcolony.model.Obstacle;
import io.github.antcolony.model.Surrounding;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SoftwareAgent1 extends Hivemind{

    Random random = new Random();
    public SoftwareAgent1(List<Ant> antList, AntQueen queen) {
        super(antList,queen );
    }
    private enum Memory {
        INIT, SCOUT, RETURN, COLLECTING, START_TRACE, SET_TRACE, FOLLOW_TRACE,
    }

    private enum Pheromones {

    }

    // Memory:
    // 0: Ant mode
    // 1: "Target" Direction
    // 2: Last Move

    @Override
    public void antBehaviour(Ant ant) {

        if(ant.getMemory()[0] == Memory.INIT.ordinal()){
            // Setting the "Ant mode"
            ant.getMemory()[0] = Memory.SCOUT.ordinal();
            ant.getMemory()[1] = random.nextInt(4); // the 1st slot is the direction the ant will head to
        }
        if(ant.getMemory()[0] == Memory.SCOUT.ordinal()) {
            scoutBehaviour(ant);
        } else if(ant.getMemory()[0] == Memory.RETURN.ordinal()){
            returnBehaviour(ant);
        }
    }

    private void scoutBehaviour(Ant ant){
        Direction lastMove = Direction.values()[ant.getMemory()[2]];
        Direction targetDirection = Direction.values()[ant.getMemory()[1]];

        if(lastMove != targetDirection){
            if (!executeMove(targetDirection, ant)) {
                List<GameElement> surroundings = ant.getSurroundings(translateDirection(targetDirection));
                if (!(surroundings.isEmpty()) && surroundings.get(0) instanceof Border) {
                    // Found no Food in this direction... switching direction
                    ant.getMemory()[1] = getNewDirection(targetDirection).ordinal();
                    scoutBehaviour(ant);
                } else if (!(surroundings.isEmpty()) && surroundings.get(0) instanceof Obstacle) {
                    handleObstacles(translateDirection(targetDirection), ant);
                } else if(!(surroundings.isEmpty()) && surroundings.get(0) instanceof Food){
                    handleFoodCollection(ant, surroundings.get(0));
                }
            }
        }else{
            moveInRandomDirection(targetDirection, ant);
        }

    }

    private Surrounding translateDirection(Direction direction){
        switch (direction){
            case UP: return Surrounding.TOP;
            case RIGHT: return Surrounding.RIGHT;
            case DOWN: return Surrounding.BOTTOM;
            default: return Surrounding.LEFT;
        }
    }

    private Direction getNewDirection(Direction oldDirection){
        Direction newDirection;
        do {
            newDirection = Direction.values()[random.nextInt(4)];
        }while(newDirection.ordinal() == oldDirection.ordinal());

        return newDirection;
    }

    private void moveInRandomDirection(Direction direction, Ant ant){
        ArrayList<Direction> directions = new ArrayList<>();
        switch (direction){
            case UP:
                directions.add(Direction.UP);
                directions.add(Direction.RIGHT);
                directions.add(Direction.LEFT);
                break;
            case RIGHT:
                directions.add(Direction.DOWN);
                directions.add(Direction.UP);
                directions.add(Direction.RIGHT);
                break;
            case DOWN:
                directions.add(Direction.DOWN);
                directions.add(Direction.LEFT);
                directions.add(Direction.RIGHT);
                break;
            default:
                directions.add(Direction.DOWN);
                directions.add(Direction.LEFT);
                directions.add(Direction.UP);
                break;
        }
        do {
            Direction movingTowards = directions.get(random.nextInt(directions.size()));
            if (executeMove(movingTowards, ant)) {
                return;
            } else {
                directions.remove(movingTowards);
            }
        }while(!directions.isEmpty());
    }

    private boolean executeMove(Direction direction, Ant ant){
        if(ant.moveInDirection(direction)){
            ant.getMemory()[2] = direction.ordinal();
            return true;
        }
        return false;
    }

    private void handleObstacles(Surrounding surrounding, Ant ant){
        List<GameElement> listElements;
        switch (surrounding){
            case TOP:
            case BOTTOM:
                listElements = ant.getSurroundings(Surrounding.RIGHT);
                if(listElements.isEmpty()){
                    executeMove(Direction.RIGHT, ant);
                }else{
                    executeMove(Direction.LEFT, ant);
                }
                break;
            case LEFT:
            case RIGHT:
                listElements = ant.getSurroundings(Surrounding.TOP);
                if(listElements.isEmpty()){
                    executeMove(Direction.UP, ant);
                }else{
                    executeMove(Direction.DOWN, ant);
                }
                break;
            default:
                break;
        }

    }

    private void handleFoodCollection(Ant ant, GameElement foodElement){
        Food food = (Food) foodElement;
        int pickUpAmount = ant.pickUpFood(food);
        System.out.println(pickUpAmount);
        if(pickUpAmount > 0){
            // Switching mode to collecting mode
            ant.getMemory()[0] = Memory.RETURN.ordinal();
            //switching direction to opposite
            Direction reversedDirection = reverseDirection(Direction.values()[ant.getMemory()[1]]);
            ant.getMemory()[1] = reversedDirection.ordinal();

//            try{
//                ant.createNewPheromoneTrace(1);
//                ant.addPheromone(1);
//            }catch (TraceAlreadyExistsException e){
//                ant.addPheromone(1);
//            }
            returnBehaviour(ant);
            return;
        }
        //scoutBehaviour(ant);
    }

    private void returnBehaviour(Ant ant){
        Direction lastMove = Direction.values()[ant.getMemory()[2]];
        Direction targetDirection = Direction.values()[ant.getMemory()[1]];

        if(lastMove != targetDirection){
            if (!executeMove(targetDirection, ant)) {
                List<GameElement> surroundings = ant.getSurroundings(translateDirection(targetDirection));
                if (!(surroundings.isEmpty()) && surroundings.get(0) instanceof Border) {
                    // Found no Food in this direction... switching direction
                    ant.getMemory()[1] = getNewDirection(targetDirection).ordinal();
                    returnBehaviour(ant);
                } else if (!(surroundings.isEmpty()) && (surroundings.get(0) instanceof Obstacle || surroundings.get(0) instanceof Food)) {
                    handleObstacles(translateDirection(targetDirection), ant);
                } else if(!(surroundings.isEmpty()) && surroundings.get(0) instanceof AntHill){
                    ant.depositFood();
                    Direction reversedDirection = reverseDirection(Direction.values()[ant.getMemory()[1]]);
                    ant.getMemory()[1] = reversedDirection.ordinal();
                    ant.getMemory()[0] = Memory.SCOUT.ordinal();
                    scoutBehaviour(ant);
                }
            }
//            ant.addPheromone(1);
            return;
        }else{
            moveInRandomDirection(targetDirection, ant);
        }
    }

    private Direction reverseDirection(Direction direction){
        switch (direction){
            case UP:
                return Direction.DOWN;
            case RIGHT:
                return Direction.LEFT;
            case DOWN:
                return Direction.UP;
            default:
                return Direction.RIGHT;
        }
    }

    @Override
    public void queenBehaviour(AntQueen queen) {

    }

}
