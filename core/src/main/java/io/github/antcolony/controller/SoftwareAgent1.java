package io.github.antcolony.controller;

import io.github.antcolony.exceptions.TraceAlreadyExistsException;
import io.github.antcolony.model.Ant;
import io.github.antcolony.model.AntHill;
import io.github.antcolony.model.AntQueen;
import io.github.antcolony.model.Border;
import io.github.antcolony.model.Direction;
import io.github.antcolony.model.Food;
import io.github.antcolony.model.GameElement;
import io.github.antcolony.model.Location;
import io.github.antcolony.model.Obstacle;
import io.github.antcolony.model.Pheromone;
import io.github.antcolony.model.Surrounding;

import java.awt.print.PrinterJob;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class SoftwareAgent1 extends Hivemind{

    Random random = new Random();
    public SoftwareAgent1(List<Ant> antList, AntQueen queen) {
        super(antList,queen );
    }
    private enum Memory {
        INIT, SCOUT, RETURN, COLLECTING
    }

    // Memory:
    // 0: Ant mode
    // 1: "Target" Direction
    // 2: Last Move
    // 3: Creating TraceID
    // 4: Following Trace -> if 0, no trace if followed
    // 8: Last x-coord
    // 9: Last y-coord



    // Pheromones:
    // Pheromones with the ID 1 are always "TO_HOME" Pheromones
    // All other pheromones leads to food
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
        ant.getMemory()[8] = ant.getLocation().getXCoordinate();
        ant.getMemory()[9] = ant.getLocation().getYCoordinate();
        if(ant.moveInDirection(direction)){
            ant.getMemory()[2] = direction.ordinal();
            return true;
        }
        return false;
    }

    private boolean executeMove(Location location, Ant ant){
        Direction direction = Direction.UP;

        if(location.getYCoordinate() != ant.getLocation().getYCoordinate()){
            if(location.getYCoordinate() > ant.getLocation().getYCoordinate()){
                direction = Direction.UP;
            }else{
                direction = Direction.DOWN;
            }
        }
        if(location.getXCoordinate() != ant.getLocation().getXCoordinate()){
            if(location.getYCoordinate() > ant.getLocation().getYCoordinate()){
                direction = Direction.RIGHT;
            }else{
                direction = Direction.LEFT;
            }
        }

        ant.getMemory()[8] = ant.getLocation().getXCoordinate();
        ant.getMemory()[9] = ant.getLocation().getYCoordinate();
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

        if(pickUpAmount > 0){
            // Switching mode to collecting mode
            ant.getMemory()[0] = Memory.RETURN.ordinal();
            //switching direction to opposite
            Direction reversedDirection = reverseDirection(Direction.values()[ant.getMemory()[1]]);
            ant.getMemory()[1] = reversedDirection.ordinal();

            List<Pheromone> surroundingPheromonesList = getSurroundingPheromonesAsList(ant);
            if(!surroundingPheromonesList.isEmpty()){
                Pheromone followUpTrace = surroundingPheromonesList.stream()
                    .max((pheromone1, pheromones2) -> {
                        if(pheromone1.getCurrentIntensity() == pheromones2.getCurrentIntensity()){
                            return 0;
                        } else if(pheromone1.getCurrentIntensity() > pheromones2.getCurrentIntensity()){
                            return 1;
                        }
                        return -1;
                    }).get();
                ant.getMemory()[4] = followUpTrace.getPheromoneTraceId();
            }

            createNewTrace(ant);
            returnBehaviour(ant);
            return;
        }
        //scoutBehaviour(ant);
    }

    private void returnBehaviour(Ant ant){

        if(ant.getMemory()[4] != 0){
            List<Pheromone> surroundingPheromonesList = getSurroundingPheromonesAsList(ant);
            List<Pheromone> followingTrace = surroundingPheromonesList.stream()
                .filter(pheromone -> pheromone.getPheromoneTraceId() == ant.getMemory()[4])
                .collect(Collectors.toList());;
            Pheromone latestPheromone = followingTrace.stream().max((pheromone1, pheromones2) -> {
                if(pheromone1.getCurrentIntensity() == pheromones2.getCurrentIntensity()){
                    return 0;
                } else if(pheromone1.getCurrentIntensity() > pheromones2.getCurrentIntensity()){
                    return 1;
                }
                return -1;
            }).get();

            executeMove(latestPheromone.getLocation(), ant);
            //TODO Logik fertig machen

        }

        Direction lastMove = Direction.values()[ant.getMemory()[2]];
        Direction targetDirection = Direction.values()[ant.getMemory()[1]];

        if(lastMove != targetDirection){
            if (!executeMove(targetDirection, ant)) {
                List<GameElement> surroundings = ant.getSurroundings(translateDirection(targetDirection));
                if (!(surroundings.isEmpty()) && surroundings.get(0) instanceof Border) {
                    // Found not Food in this direction... switching direction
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

    private void createNewTrace(Ant ant){
        int traceID = random.nextInt(1, 1000);
        try{
            ant.createNewPheromoneTrace(traceID);
            // setting SET_TRACE mode...
            //ant.addPheromone(1);
            ant.getMemory()[3] = traceID;
        }catch (TraceAlreadyExistsException e){
            createNewTrace(ant);
        }
    }

    private List<Pheromone> getSurroundingPheromonesAsList(Ant ant){
        List<Pheromone>[][] surroundingPheromones = ant.getSurroundingPheromones();
        List<Pheromone> surroundingPheromonesList = new ArrayList<>();

        for (int i = 0; i < surroundingPheromones.length; i++) {
            for (int j = 0; j < surroundingPheromones[i].length; j++) {
                if(!surroundingPheromones[i][j].isEmpty()){
                    surroundingPheromonesList.addAll(surroundingPheromones[i][j]);
                }
            }
        }
        return surroundingPheromonesList;
    }

    @Override
    public void queenBehaviour(AntQueen queen) {

    }

}
