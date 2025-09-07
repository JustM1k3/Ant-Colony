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
        INIT, SCOUT, COLLECTING, TO_FOOD, TO_HOME
    }

    // Memory:
    // 0: Ant mode
    // 1: "Target" Direction
    // 2: Last Move
    // 3: Creating TraceID
    // 4: Following Trace -> if 0, no trace if followed
    // 5: Border Collisions
    // 8: Last x-coord
    // 9: Last y-coord

    // Pheromones:
    // Pheromones with the ID 0 - 999 are always "TO_HOME" Pheromones
    // All other pheromones leads to food

    @Override
    public void antBehaviour(Ant ant) {
        if(ant.getMemory()[0] == Memory.INIT.ordinal()){
            ant.getMemory()[0] = Memory.SCOUT.ordinal(); // Setting the "Ant mode"
            ant.getMemory()[1] = random.nextInt(4); // Setting a random direction
        }
        if(ant.getMemory()[0] == Memory.SCOUT.ordinal()) {
            scoutBehaviour(ant);
        }
        else if(ant.getMemory()[0] == Memory.COLLECTING.ordinal()){
            collectingBehaviour(ant);
        }
        else if(ant.getMemory()[0] == Memory.TO_HOME.ordinal()){
            scoutBehaviour(ant);
        }
        else if(ant.getMemory()[4] != 0){
            followTrace(ant);
        }

        if(ant.getMemory()[3] != 0){ // If the ant has an "Creating TraceID" set, it'll add a pheromone at the end of its turn
            ant.addPheromone(ant.getMemory()[3]);
        }
    }

    /**
     * Defines the behavior of an ant in "SCOUT or TO_HOME" mode.
     * It searches for food, follows pheromone traces, or moves around to explore.
     */
    private void scoutBehaviour(Ant ant){
        List<GameElement> surroundings = getSurroundingsAsList(ant);
        for (GameElement element : surroundings) {
            if (element instanceof Food) {
                handleFoodCollection(ant, element);
                break;
            }
        }
        if(ant.getMemory()[4] != 0){
            followTrace(ant);
            return;
        }else if(searchForFollowingTrace(ant)) {
            //ant.getMemory()[0] = Memory.SCOUT.ordinal();
            followTrace(ant);
            return;
        }

        // If in TO_HOME mode, the ant will go straight to the anthill until it finds Food or a pheromone trace
        if(ant.getMemory()[0] == Memory.TO_HOME.ordinal()){
            surroundings.forEach(element -> {
                if(element instanceof AntHill && (((AntHill) element).getColonyID() == ant.getColonyID())){
                    ant.getMemory()[0] = Memory.SCOUT.ordinal();
                }
            });
            moveToward(ant.getAntHillLocation(), ant);
            return;
        }
        executeMove(ant);
    }

    /**
     * If an ant find food it tries to pick it up.
     * If it didn't picked it up, it's most likely because it can't reach it, so it need to get closer.
     * If the food got picked up, the ant switches to "COLLECTING" mode
     */
    private void handleFoodCollection(Ant ant, GameElement foodElement){
        Food food = (Food) foodElement;
        int pickUpAmount = ant.pickUpFood(food);

        if(pickUpAmount > 0){
            switchAntMode(ant, Memory.COLLECTING);

            //Every time an ant finds foot, it starts to create "TO_FOOD" pheromones
            createNewTrace(ant, new int[] {1000,10000});
            collectingBehaviour(ant);
            return;
        }
        ant.moveToward(food.getLocation());
    }


    /**
     * The ant tries to follow a "TO_HOME" Trace. If it can't find a trace nearby it moves randomly in the direction
     * it came from before picking up the food.
     */
    private void collectingBehaviour(Ant ant){
        // If there is the correct Anthill nearby, the ant will deposit it's food
        List<GameElement> surroundings = getSurroundingsAsList(ant);
        for (GameElement element : surroundings) {
            if (element instanceof AntHill && ((AntHill) element).getColonyID() == ant.getColonyID()) {
                //The ant deposits it's food in the hill and switches its mode to SCOUT again.
                if(ant.depositFood()){
                    switchAntMode(ant, Memory.SCOUT);
                    antBehaviour(ant);
                    return;
                }
                // depositFood returns false, the ant cant reach the anthill and needs to get closer to it
                moveToward(ant.getAntHillLocation(), ant);
                return;
            }
        }
        moveToward(ant.getAntHillLocation(), ant);
    }

    /**
     * Moves the ant one step towards its home anthill and handles obstacles if it gets stuck.
     */
    private void moveToward(Location location, Ant ant){
        ant.getMemory()[8] = ant.getLocation().getXCoordinate();
        ant.getMemory()[9] = ant.getLocation().getYCoordinate();
        Location antLocation = ant.getLocation();
        Direction direction = ant.moveToward(location);
        if(direction != null){
            ant.getMemory()[2] = direction.ordinal();
            if(antLocation == ant.getLocation()){
                handleObstacles(translateDirectionToSurrounding(direction), ant);
            }
        }
    }

    /**
     * The logic for following a pheromone trace. The ant looks for the next pheromone
     * in the trace and moves towards it. Switches to random movement if trace is lost
     */
    private void followTrace(Ant ant){
        List<Pheromone> followingTrace = getPheromonesInTargetDirection(ant).stream()
            .filter(pheromone -> pheromone.getPheromoneTraceId() == ant.getMemory()[4])
            .toList();

        Location alreadyVisited = new Location(ant.getMemory()[8], ant.getMemory()[9]);

        // Filters out the Pheromone which isn't an alreadyVisited pheromone or the one the ant is standing on at the moment
        // After that it takes the pheromone with the lowest intensity because thats the one closest to the Food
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

    private Direction getNewRandomDirection(Direction oldDirection){
        Direction newDirection;
        do {
            newDirection = Direction.values()[random.nextInt(4)];
        }while(newDirection.ordinal() == oldDirection.ordinal());

        return newDirection;
    }

    /**
     * Moves the ant in a random direction leading in the target direction
     * ensures, that the ant doesn't go backwards
     */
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

    /**
     * Executes the primary movement logic for an ant witch doesn't follows a trace. Every second move it tries to move the ant in its
     * target direction, the other times it moves the ant random with moveInRandomDirection.
     * It reacts to collisions with borders or obstacles, and adjusts its direction.
     * If an ant collides a second time with a border, the ant gets set into TO_HOME mode
     */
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
                    ant.getMemory()[1] = getNewRandomDirection(targetDirection).ordinal();
                    ant.getMemory()[5] = ant.getMemory()[5] + 1; // adding one border collisions
                    if(ant.getMemory()[5] >= 2){
                        switchAntMode(ant, Memory.TO_HOME);
                        antBehaviour(ant);
                    }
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

    /**
     * Moves the ant one step closer to a target location. `prioWay` determines
     * whether to align the X or Y axis first.
     */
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

    /**
     * Obstacle avoidance logic. If the path is blocked,
     * the ant tries to move sideways.
     */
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

    /**
     * Scans the ant's surroundings for pheromone traces. If a trace is found,
     * the ant stores its ID to follow it.
     */
    private boolean searchForFollowingTrace(Ant ant){
        List<Pheromone> surroundingPheromonesList = getSurroundingPheromonesAsList(ant);

        if(!surroundingPheromonesList.isEmpty()){
            Optional<Pheromone> followUpTrace = surroundingPheromonesList.stream()
                .filter(pheromone -> (pheromone.getPheromoneTraceId() != ant.getMemory()[3]))
                .max(Comparator.comparingInt(Pheromone::getCurrentIntensity));
            if(followUpTrace.isPresent()){
                ant.getMemory()[4] = followUpTrace.get().getPheromoneTraceId();
                return true;
            }
        }
        return false;
    }

    /**
     * Creates a new pheromone trail with a random ID within the given bounds.
     * It calls itself recursively if the generated ID already exists.
     */
    private void createNewTrace(Ant ant, int[] bound){
        int traceID = random.nextInt(bound[0], bound[1]);
        try{
            ant.createNewPheromoneTrace(traceID);
            ant.addPheromone(traceID);
            // setting SET_TRACE mode...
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
        List<Pheromone> allPheromones = getSurroundingPheromonesAsList(ant);
        int antX = ant.getLocation().getXCoordinate();
        int antY = ant.getLocation().getYCoordinate();
        int minX,maxX,minY,maxY;
        switch (Direction.values()[ant.getMemory()[1]]){
            case UP:
                minX = antX - 1;
                maxX = antX + 1;
                minY = antY;
                maxY = antY + 1;
                break;
            case RIGHT:
                minX = antX;
                maxX = antX + 1;
                minY = antY - 1;
                maxY = antY + 1;
                break;
            case DOWN:
                minX = antX - 1;
                maxX = antX + 1;
                minY = antY - 1;
                maxY = antY;
                break;
            default:
                minX = antX - 1;
                maxX = antX;
                minY = antY - 1;
                maxY = antY + 1;
                break;
        }
        List<Pheromone> pheromonesInTargetDirection = new ArrayList<>();

        allPheromones.forEach(pheromone -> {
            int pX = pheromone.getLocation().getXCoordinate();
            int pY = pheromone.getLocation().getYCoordinate();
            if(pX >= minX && pX <= maxX && pY >= minY && pY <= maxY){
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

    private void switchAntMode(Ant ant, Memory mode){

        ant.getMemory()[0] = mode.ordinal();
        //switching direction to opposite
        Direction reverseDirection;
        switch (Direction.values()[ant.getMemory()[1]]) {
            case UP:
                reverseDirection = Direction.DOWN;
                break;
            case DOWN:
                reverseDirection = Direction.UP;
                break;
            case LEFT:
                reverseDirection = Direction.RIGHT;
                break;
            default:
                reverseDirection = Direction.LEFT;
                break;
        }
        ant.getMemory()[1] = reverseDirection.ordinal();
        ant.getMemory()[3] = 0; // resetting the "creating Pheromone slot"
        ant.getMemory()[4] = 0; // resetting the "follow Pheromone"
        ant.getMemory()[5] = 0; // resetting border collisions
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
