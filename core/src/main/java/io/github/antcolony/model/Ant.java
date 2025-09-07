package io.github.antcolony.model;

import io.github.antcolony.exceptions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class Ant extends GameElement{
    private static final boolean IS_ANT_STACKABLE = true;
    public final int MAX_CARRY_CAPACITY = Settings.getAntMaxCarryCapacity();
    private static final int ANT_VIEW_DISTANCE = 1;
    private final int EARLIEST_DEATH_AGE = Settings.getEarliestDeathAge();
    private final int LATEST_DEATH_AGE = Settings.getLatestDeathAge();
    private final int calculatedDeathAge;
    private final int colonyID;
    private int age = 0;
    private final Map map;
    private boolean hasMoved = false;
    private Direction lastMove = Direction.UP;
    private int carriedFood = 0;
    private final AntHill antHill;
    private final int[] antMemory = new int[10];
    private final Random random = new Random();

    public Ant(Location spawnLocation, Map map, int colonyID){
        super(spawnLocation, IS_ANT_STACKABLE);
        calculatedDeathAge = new Random().nextInt(EARLIEST_DEATH_AGE, LATEST_DEATH_AGE+1);
        this.map = map;
        this.colonyID = colonyID;
        this.antHill = map.getAntHill(colonyID);
    }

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

    /**
     * checks if an ant tries to move to an already occupied field
     * */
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
    /**
    * @return 2-dimensional Array of the ant's field of view
    * */
    @SuppressWarnings("unchecked")
    public List<GameElement>[][] getSurroundings(){
        List<GameElement>[][] surroundings = new ArrayList[1+2*ANT_VIEW_DISTANCE][1+2*ANT_VIEW_DISTANCE];
        Location center = getLocation();

        for(int i = 0; i <= ANT_VIEW_DISTANCE*2; i++){
            for(int j = 0; j <= ANT_VIEW_DISTANCE*2; j++){
                int x = center.getXCoordinate() - ANT_VIEW_DISTANCE + i;
                int y = center.getYCoordinate() - ANT_VIEW_DISTANCE + j;
                try{
                    surroundings[i][j] = map.getField(x, y).stream()
                        .filter(element -> !(element instanceof Pheromone && ((Pheromone) element).getColonyID() != colonyID))
                        .collect(Collectors.toList());
                }catch(MapOutOfBoundsException e) {
                    surroundings[i][j] = new ArrayList<>();
                }
            }
        }
        return surroundings;
    }
    /**
     * @return ArrayList of the elements on the specified field
     * */
    public List<GameElement> getSurroundings(Surrounding direction) throws InvalidDirectionException{
        List<GameElement>[][] surroundings = getSurroundings();

        switch (direction){
            case TOP_LEFT: return surroundings[0][2];
            case TOP: return surroundings[1][2];
            case TOP_RIGHT: return surroundings[2][2];
            case LEFT: return surroundings[0][1];
            case CENTER: return surroundings[1][1];
            case RIGHT: return surroundings[2][1];
            case BOTTOM_LEFT: return surroundings[0][0];
            case BOTTOM: return surroundings[1][0];
            case BOTTOM_RIGHT: return surroundings[2][0];
            default: throw new InvalidDirectionException();
        }
    }

    public void createNewPheromoneTrace(int traceId) throws TraceAlreadyExistsException{
        if(map.getPheromoneTraces().containsKey(traceId)){
            throw new TraceAlreadyExistsException();
        }
        map.getPheromoneTraces().put(traceId, new Pheromone(this.getLocation(), traceId, colonyID));
    }

    public int createNewPheromoneTrace(){
        int traceId = random.nextInt(10000);
        while(map.getPheromoneTraces().containsKey(traceId)){
            traceId = random.nextInt(10000);
        }
        map.getPheromoneTraces().put(traceId, new Pheromone(this.getLocation(), traceId, colonyID));
        return traceId;
    }

    /**
     *
     * Adds a pheromone to the location of the ant. If there is already a pheromone with the same
     * ID, the intensity will be reset
     *
     * @param traceId the ID of the Pheromone
     * @throws TraceDoesNotExistException If there is no PheromoneTrace with the given ID,
     * a TraceDoesNotExistException will be thrown
     */
    public void addPheromone(int traceId) throws TraceDoesNotExistException{
        if(!map.getPheromoneTraces().containsKey(traceId)){
            throw new TraceDoesNotExistException();
        }
        for (Pheromone currPheromone : map.getPheromones(getLocation())) {
            if (currPheromone.getPheromoneTraceId() == traceId) {
                currPheromone.resetIntensity();
                return;
            }
        }
        Pheromone pheromone = new Pheromone(this.getLocation(), traceId, colonyID);
        map.getPheromoneTraces().put(traceId, pheromone);
        map.getField(this.getLocation()).add(pheromone);
    }

    /**
     * @return a 2-dimensional array of lists of pheromones surrounding the ant
     * with a radius of one
     * */
    @SuppressWarnings("unchecked")
    public List<Pheromone>[][] getSurroundingPheromones(){
        List<Pheromone>[][] surroundings = new ArrayList[1+2*ANT_VIEW_DISTANCE][1+2*ANT_VIEW_DISTANCE];
        Location center = getLocation();

        for(int i = 0; i <= ANT_VIEW_DISTANCE*2; i++){
            for(int j = 0; j <= ANT_VIEW_DISTANCE*2; j++){
                int x = center.getXCoordinate() - ANT_VIEW_DISTANCE + i;
                int y = center.getYCoordinate() - ANT_VIEW_DISTANCE + j;
                try{

                    surroundings[i][j] = map.getPheromones(x, y).stream().filter(pheromone -> pheromone.getColonyID() == colonyID).collect(
                        Collectors.toList());
                }catch(MapOutOfBoundsException e) {
                    surroundings[i][j] = new ArrayList<>();
                }
            }
        }
        return surroundings;
    }

    /**
     * If the ant isn't close enough, it'll return 0
     * */
    public int pickUpFood(Food food){
        if(getLocation().getDistance(food.getLocation()) == 0){
            int remainingCapacity = MAX_CARRY_CAPACITY - carriedFood;
            int takeOutAmount = food.reduceFood(remainingCapacity);
            carriedFood += takeOutAmount;
            return takeOutAmount;
        }else{
            return 0;
        }
    }

    /**
     * @return true, if the ant close enough to the anthill and deposits its food
     *
     * */
    public boolean depositFood(){
        if(getLocation().getDistance(antHill.getLocation()) == 0){
            antHill.depositFood(carriedFood);
            carriedFood = 0;
            return true;
        }else{
           return false;
        }
    }

    public Direction moveToward(Location destination) {
        Location currentLocation = this.getLocation();

        boolean needsXMove = currentLocation.getXCoordinate() != destination.getXCoordinate();
        boolean needsYMove = currentLocation.getYCoordinate() != destination.getYCoordinate();
        Direction xDirection = null;
        Direction yDirection = null;

        if (needsYMove) {
            yDirection = (currentLocation.getYCoordinate() > destination.getYCoordinate()) ? Direction.DOWN : Direction.UP;
        }

        if (needsXMove) {
            xDirection = (currentLocation.getXCoordinate() > destination.getXCoordinate()) ? Direction.LEFT : Direction.RIGHT;
        }

        if (needsXMove && needsYMove) {
            if (new Random().nextInt(2) == 0) {
                moveInDirection(xDirection);
                return xDirection;
            } else {
                moveInDirection(yDirection);
                return yDirection;
            }
        } else if (needsXMove) {
            moveInDirection(xDirection);
            return xDirection;
        } else if (needsYMove) {
            moveInDirection(yDirection);
            return yDirection;
        }
        return null;
    }

    public int getAge() {
        return age;
    }

    protected void setAge(int age) {
        this.age = age;
    }

    public int getCalculatedDeathAge() {
        return calculatedDeathAge;
    }

    public int getColonyID() {
        return colonyID;
    }

    protected void resetHasMoved(){
        hasMoved = false;
    }

    public Direction getLastMove() {
        return lastMove;
    }

    public int getCarriedFood(){
        return carriedFood;
    }

    public Location getAntHillLocation() {
        return antHill.getLocation();
    }

    /**
     * Provides the ants with the ability to store 10 integer values.
     * */
    public int[] getMemory() {
        return antMemory;
    }
}
