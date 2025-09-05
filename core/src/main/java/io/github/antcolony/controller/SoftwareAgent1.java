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
import io.github.antcolony.model.Pheromone;
import io.github.antcolony.model.Settings;
import io.github.antcolony.model.Surrounding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;


/**
 * - The queen must eat to avoid starvation.
 * - She receives a defined amount of “starvation damage” each round based on the difficulty.
 * - She needs a defined amount of “food” to lay an egg based on the difficulty.
 * */

public class SoftwareAgent1 extends Hivemind{

    Random random = new Random();
    public SoftwareAgent1(List<Ant> antList, AntQueen queen) {
        super(antList,queen );
    }
    private enum Memory {
        INIT, SCOUT, COLLECTING, TO_FOOD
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
    // Pheromones with the ID 0 are always "FROM_HOME" Pheromones
    // Pheromones with the ID 1 - 999 are always "TO_HOME" Pheromones
    // All other pheromones leads to food
    @Override
    public void antBehaviour(Ant ant) {
        if(ant.getMemory()[0] == Memory.INIT.ordinal()){
            // Setting the "Ant mode"
            ant.getMemory()[0] = Memory.SCOUT.ordinal();
            ant.getMemory()[1] = random.nextInt(4);
            ant.getMemory()[5] = Pheromone.INITIAL_INTENSITY/Pheromone.DILUTION_RATE;
            createNewTrace(ant, new int[] {1,1000}); // creating "TO_HOME" Pheromones
        }
        if(ant.getMemory()[0] == Memory.SCOUT.ordinal()) {
            scoutBehaviour(ant);
        }
        else if(ant.getMemory()[0] == Memory.COLLECTING.ordinal()){
            collectingBehaviour(ant);
        } else if(ant.getMemory()[4] != 0){
            followTrace(ant);
        }

        if(ant.getMemory()[5] == 0){
            ant.getMemory()[3] = 0;
            ant.getMemory()[5] = Pheromone.INITIAL_INTENSITY/Pheromone.DILUTION_RATE;
        }

        if(ant.getMemory()[3] != 0){
            ant.getMemory()[5] = ant.getMemory()[5] - 1;
            ant.addPheromone(ant.getMemory()[3]);
        }
    }

    private void scoutBehaviour(Ant ant){
        List<GameElement> surroundings = getSurroundingsAsList(ant);
        for (GameElement element : surroundings) {
            if (element instanceof Food) {
                if(!handleFoodCollection(ant, element)){
                    if(!moveToLocation(((Food) element).getLocation(), ant, 1)){
                        if(!moveToLocation(((Food) element).getLocation(), ant, 2)){
                            executeMove(ant);
                        }
                        return;
                    }
                }
                break;
            }
        }

        if(ant.getMemory()[4] != 0){
            followTrace(ant);
            return;
        }else if(searchForFollowingTrace(ant)) {
            followTrace(ant);
            return;
        }

        executeMove(ant);
    }

    private void collectingBehaviour(Ant ant){
        List<GameElement> surroundings = getSurroundingsAsList(ant);
        for (GameElement element : surroundings) {
            if (element instanceof AntHill && ((AntHill) element).getColonyID() == ant.getColonyID()) {
                depositFood(ant, (AntHill) element);
                return;
            }
        }

        if(ant.getMemory()[4] != 0){
            followTrace(ant);
            return;
        }else if(searchForFollowingTrace(ant)) {
            followTrace(ant);
            return;
        }

        executeMove(ant);
    }

//    private void toFoodBehaviour(Ant ant){
//        List<GameElement> surroundings = getSurroundingsAsList(ant);
//        for (GameElement element : surroundings) {
//            if (element instanceof Food) {
//                if(handleFoodCollection(ant, element)){
//                    return;
//                }else{
//                    if(!moveToLocation(((Food) element).getLocation(), ant, 1)){
//                        moveToLocation(((Food) element).getLocation(), ant, 2);
//                    }
//                };
//            }
//        }
//        if(ant.getMemory()[4] != 0){
//            followTrace(ant);
//            return;
//        }else if(searchForFollowingTrace(ant)) {
//            followTrace(ant);
//            return;
//        }
//        executeMove(ant);
//    }

    private void followTrace(Ant ant){
        List<Pheromone> surroundingPheromonesList = getPheromonesInTargetDirection(ant);
        List<Pheromone> followingTrace = surroundingPheromonesList.stream()
            .filter(pheromone -> pheromone.getPheromoneTraceId() == ant.getMemory()[4])
            .collect(Collectors.toList());

        Location alreadyVisited = new Location(ant.getMemory()[8], ant.getMemory()[9]);
        Optional<Pheromone> latestPheromone = followingTrace.stream()
            .filter(pheromone -> pheromone.getLocation() != alreadyVisited && pheromone.getLocation() != ant.getLocation())
            .min(Comparator.comparingInt(Pheromone::getCurrentIntensity));
        if(latestPheromone.isPresent()){
            if(!moveToLocation(latestPheromone.get().getLocation(), ant, 1)){
                if(!moveToLocation(latestPheromone.get().getLocation(), ant, 2)){
                    ant.getMemory()[4] = 0;
                    executeMove(ant);
                }
            }
        }else{
            ant.getMemory()[3] = 0;
            ant.getMemory()[4] = 0;
            executeMove(ant);
        }
    }

    private Surrounding translateDirectionToSurrounding(Direction direction){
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

    private int moveInRandomDirection(Direction direction, Ant ant) {
        List<Direction> directionList = new ArrayList<>();

        switch (direction) {
            case UP:
                directionList = Arrays.asList(Direction.UP, Direction.LEFT, Direction.RIGHT);
                break;
            case RIGHT:
                directionList = Arrays.asList(Direction.RIGHT, Direction.UP, Direction.DOWN);
                break;
            case DOWN:
                directionList = Arrays.asList(Direction.DOWN, Direction.LEFT, Direction.RIGHT);
                break;
            case LEFT:
                directionList = Arrays.asList(Direction.LEFT, Direction.UP, Direction.DOWN);
                break;
        }

        List<Direction> shuffle = new ArrayList<>(directionList);
        Collections.shuffle(shuffle, random);

        for (Direction dir : shuffle) {
            if (ant.moveInDirection(dir)) {
                return dir.ordinal();
            }
        }
        return -1;
    }

    private boolean executeMove(Ant ant){
        Direction lastMove = Direction.values()[ant.getMemory()[2]];
        Direction targetDirection = Direction.values()[ant.getMemory()[1]];
        ant.getMemory()[8] = ant.getLocation().getXCoordinate();
        ant.getMemory()[9] = ant.getLocation().getYCoordinate();

        if(lastMove != targetDirection){
            if (!ant.moveInDirection(targetDirection)) {
                List<GameElement> directionSurroundings = ant.getSurroundings(translateDirectionToSurrounding(targetDirection));
                if (!(directionSurroundings.isEmpty()) && directionSurroundings.get(0) instanceof Border) {
                    // Found no Food in this direction... switching direction
                    ant.getMemory()[1] = getNewDirection(targetDirection).ordinal();
                    return executeMove(ant);
                } else if (!(directionSurroundings.isEmpty()) && (!directionSurroundings.get(0).isStackable())) {
                    return handleObstacles(translateDirectionToSurrounding(targetDirection), ant);
                }
            }
            ant.getMemory()[2] = targetDirection.ordinal();
            return true;
        }else{
            int directionOrdinal = moveInRandomDirection(targetDirection, ant);
            if(directionOrdinal != -1){
                ant.getMemory()[2] = directionOrdinal;
                return true;
            }
            return false;
        }
    }

    private boolean moveToLocation(Location location, Ant ant, int prioWay) {
        Direction direction = null;

        // Erst Y-Achse angleichen
        if(prioWay == 1){
            if (location.getYCoordinate() > ant.getLocation().getYCoordinate()) {
                direction = Direction.UP;
            } else if (location.getYCoordinate() < ant.getLocation().getYCoordinate()) {
                direction = Direction.DOWN;
            }
            // Falls Y schon passt, X angleichen
            else if (location.getXCoordinate() > ant.getLocation().getXCoordinate()) {
                direction = Direction.RIGHT;
            } else if (location.getXCoordinate() < ant.getLocation().getXCoordinate()) {
                direction = Direction.LEFT;
            }
        }else {
            if (location.getXCoordinate() > ant.getLocation().getXCoordinate()) {
                direction = Direction.RIGHT;
            } else if (location.getXCoordinate() < ant.getLocation().getXCoordinate()) {
                direction = Direction.LEFT;
            } else if (location.getYCoordinate() > ant.getLocation().getYCoordinate()) {
                direction = Direction.UP;
            } else if (location.getYCoordinate() < ant.getLocation().getYCoordinate()) {
                direction = Direction.DOWN;
            }
        }

        if (direction != null && ant.moveInDirection(direction)) {
            ant.getMemory()[8] = ant.getLocation().getXCoordinate();
            ant.getMemory()[9] = ant.getLocation().getYCoordinate();
            ant.getMemory()[2] = direction.ordinal();
            return true;
        }
        return false;
    }

    private boolean handleObstacles(Surrounding surrounding, Ant ant){
        List<GameElement> listElements;
        switch (surrounding){
            case TOP:
            case BOTTOM:
                listElements = ant.getSurroundings(Surrounding.RIGHT);
                if(listElements.isEmpty()){
                    return ant.moveInDirection(Direction.RIGHT);
                }else{
                    return ant.moveInDirection(Direction.LEFT);
                }
            case LEFT:
            case RIGHT:
                listElements = ant.getSurroundings(Surrounding.TOP);
                if(listElements.isEmpty()){
                    return ant.moveInDirection(Direction.UP);
                }else{
                    return ant.moveInDirection(Direction.DOWN);
                }
            default:
                break;
        }
        return false;
    }

    private boolean handleFoodCollection(Ant ant, GameElement foodElement){
        Food food = (Food) foodElement;
        int pickUpAmount = ant.pickUpFood(food);

        if(pickUpAmount > 0){
            // Switching mode to collecting mode
            ant.getMemory()[0] = Memory.COLLECTING.ordinal();
            //switching direction to opposite
            Direction reversedDirection = reverseDirection(Direction.values()[ant.getMemory()[1]]);
            ant.getMemory()[1] = reversedDirection.ordinal();
            ant.getMemory()[3] = 0;
            ant.getMemory()[4] = 0;
            if(searchForFollowingTrace(ant)){
                createNewTrace(ant, new int[] {1000,10000});
            }
            collectingBehaviour(ant);
            return true;
        }
        return false;
        //scoutBehaviour(ant);
    }

    private boolean searchForFollowingTrace(Ant ant){
        int[] idRange = {1000, 10000};
        if(ant.getMemory()[0] == Memory.COLLECTING.ordinal()){
            idRange[0] = 0;
            idRange[1] = 1000;
        }

        List<Pheromone> surroundingPheromonesList = getSurroundingPheromonesAsList(ant);

        if(!surroundingPheromonesList.isEmpty()){
            Optional<Pheromone> followUpTrace = surroundingPheromonesList.stream()
                .filter(pheromone -> (pheromone.getPheromoneTraceId() >= idRange[0] && pheromone.getPheromoneTraceId() < idRange[1]
                    && pheromone.getPheromoneTraceId() != ant.getMemory()[3]))
                .min(Comparator.comparingInt(Pheromone::getCurrentIntensity));
            if(followUpTrace.isPresent()){
                ant.getMemory()[4] = followUpTrace.get().getPheromoneTraceId();
                return true;
            }
        }
        return false;
    }

    private Direction reverseDirection(Direction dir) {
        switch (dir) {
            case UP: return Direction.DOWN;
            case DOWN: return Direction.UP;
            case LEFT: return Direction.RIGHT;
            default: return Direction.LEFT;
        }
    }

    private void createNewTrace(Ant ant, int[] bound){
        int traceID = random.nextInt(bound[0], bound[1]);
        try{
            ant.createNewPheromoneTrace(traceID);
            // setting SET_TRACE mode...
            ant.getMemory()[5] = Pheromone.INITIAL_INTENSITY/Pheromone.DILUTION_RATE;
            ant.getMemory()[3] = traceID;
        }catch (TraceAlreadyExistsException e){
            createNewTrace(ant, bound);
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

    private List<Pheromone> getPheromonesInTargetDirection(Ant ant){
        // TODO logik zum bekommen von passenden x und y...
        List<Pheromone> allPheromones = getSurroundingPheromonesAsList(ant);
        int minX = 0;
        int maxX = 0;
        int minY = 0;
        int maxY = 0;
        switch (Direction.values()[ant.getMemory()[1]]){
            case UP:
                minX = ant.getLocation().getXCoordinate() - 1;
                maxX = ant.getLocation().getXCoordinate() + 1;
                minY = ant.getLocation().getYCoordinate();
                maxY = ant.getLocation().getYCoordinate() + 1;
                break;
            case RIGHT:
                minX = ant.getLocation().getXCoordinate();
                maxX = ant.getLocation().getXCoordinate() + 1;
                minY = ant.getLocation().getYCoordinate() - 1;
                maxY = ant.getLocation().getYCoordinate() + 1;
                break;
            case DOWN:
                minX = ant.getLocation().getXCoordinate() - 1;
                maxX = ant.getLocation().getXCoordinate() + 1;
                minY = ant.getLocation().getYCoordinate() - 1;
                maxY = ant.getLocation().getYCoordinate();
                break;
            default:
                minX = ant.getLocation().getXCoordinate() - 1;
                maxX = ant.getLocation().getXCoordinate();
                minY = ant.getLocation().getYCoordinate() - 1;
                maxY = ant.getLocation().getYCoordinate() + 1;
                break;
        }
        List<Pheromone> pheromonesInTargetDirection = new ArrayList<>();

        int finalMinX = minX;
        int finalMaxX = maxX;
        int finalMinY = minY;
        int finalMaxY = maxY;
        allPheromones.forEach(pheromone -> {
            int pX = pheromone.getLocation().getXCoordinate();
            int pY = pheromone.getLocation().getYCoordinate();
            if(pX >= finalMinX && pX <= finalMaxX && pY >= finalMinY && pY <= finalMaxY){
                pheromonesInTargetDirection.add(pheromone);
            }
        });

        return pheromonesInTargetDirection.stream().distinct().collect(Collectors.toList());
    }

    private List<GameElement> getSurroundingsAsList(Ant ant){
        List<GameElement>[][] surroundings = ant.getSurroundings();
        List<GameElement> surroundingsList = new ArrayList<>();

        for (int i = 0; i < surroundings.length; i++) {
            for (int j = 0; j < surroundings[i].length; j++) {
                if(!surroundings[i][j].isEmpty()){
                    surroundingsList.addAll(surroundings[i][j]);
                }
            }
        }
        return surroundingsList;
    }

    private void depositFood(Ant ant, AntHill antHill){
        if(ant.depositFood()){
            Direction reversedDirection = reverseDirection(Direction.values()[ant.getMemory()[1]]);
            ant.getMemory()[0] = Memory.SCOUT.ordinal();
            ant.getMemory()[1] = reversedDirection.ordinal();
            ant.getMemory()[3] = 0;
            ant.getMemory()[4] = 0;
            if(searchForFollowingTrace(ant)){
                ant.getMemory()[0] = Memory.SCOUT.ordinal();
                createNewTrace(ant, new int[] {1, 1000});
            }
            antBehaviour(ant);
            return;
        }
        if(!moveToLocation(antHill.getLocation(), ant, 1)){
            if(!moveToLocation(antHill.getLocation(), ant, 2)){
                executeMove(ant);
            }
        }
    }

    @Override
    public void queenBehaviour(AntQueen queen) {
        if(queen.getHealth() > Settings.getQueenMaxHP() * 0.5){
            queen.produceEggs(1);
        }else{
            queen.eat(10);
        }
    }

}
