package io.github.antcolony.model;
import io.github.antcolony.controller.Settings;
import io.github.antcolony.exceptions.MapOutOfBoundsException;
import org.apache.commons.collections4.MapIterator;
import org.apache.commons.collections4.MultiValuedMap;
import org.apache.commons.collections4.multimap.ArrayListValuedHashMap;

import java.util.*;

public class Map {
    private final int X_MAP_SIZE;
    private final int Y_MAP_SIZE;
    private static final int INITIAL_ANT_AMOUNT_PER_COLONY = Settings.getInitialAntAmountPerColony();
    private static final int COLONY_AMOUNT = 2;
    private final ArrayList<GameElement>[][] map;
    private final ArrayList<Ant> allAnts = new ArrayList<>();
    private final ArrayList<Ant> antColonyA = new ArrayList<>();
    private final ArrayList<Ant> antColonyB = new ArrayList<>();
    private final ArrayList<Food> foodList = new ArrayList<>();
    private final MultiValuedMap<Integer, Pheromone> pheromones = new ArrayListValuedHashMap<>();
    private static final int COLONY_A_ID = 0;
    private static final int COLONY_B_ID = 1;
    private AntHill antHillA;
    private AntHill antHillB;
    private final Random random = new Random();

    @SuppressWarnings("unchecked")
    public Map(int xSize, int ySize, boolean empty){
        X_MAP_SIZE = xSize;
        Y_MAP_SIZE = ySize;
        map = new ArrayList[X_MAP_SIZE][Y_MAP_SIZE];
        initializeMap();
        if(!empty){
            spawnGameElements();
        }
    }

    public ArrayList<GameElement> getField(Location location) throws MapOutOfBoundsException {
        return getField(location.getXCoordinate(), location.getYCoordinate());
    }

    public ArrayList<GameElement> getField(int x, int y) throws MapOutOfBoundsException {
        if(y < 0 || x < 0 ||
            y >= Y_MAP_SIZE || x >= X_MAP_SIZE){
            throw new MapOutOfBoundsException();
        }
        return map[x][y];
    }

    /**
     * @return list of pheromones in a specific location
     * */
    public List<Pheromone> getPheromones(int x, int y) throws MapOutOfBoundsException {
        ArrayList<Pheromone> pheromones = new ArrayList<>();
        if(y < 0 || x < 0 ||
            y >= Y_MAP_SIZE || x >= X_MAP_SIZE){
            throw new MapOutOfBoundsException();
        }
        map[x][y].stream().filter(gameElement -> gameElement instanceof Pheromone).forEach(pheromone -> pheromones.add((Pheromone) pheromone));
        return pheromones;
    }

    /**
     * @return list of pheromones in a specific location
     * */
    public List<Pheromone> getPheromones(Location location) throws MapOutOfBoundsException {
        return getPheromones(location.getXCoordinate(), location.getYCoordinate());
    }

    /**
     * adds a border to the empty map
     * */
    private void initializeMap(){
        for(int i = 0; i < X_MAP_SIZE; i++){
            for(int j = 0; j < Y_MAP_SIZE; j++){
                map[i][j] = new ArrayList<>();
                if(i == 0 || j == 0 || i == X_MAP_SIZE - 1|| j == Y_MAP_SIZE - 1){
                    map[i][j].add(new Border(new Location(i,j)));
                }
            }
        }

    }

    private void addElementToMap(GameElement element){
        map[element.getLocation().getXCoordinate()][element.getLocation().getYCoordinate()].add(element);
    }

    private void spawnGameElements(){
        spawnFood();
        spawnObstacle();
        spawnAntHills();
        spawnAnts();
    }

    private void spawnAnts(){
        for(int i = 0; i < INITIAL_ANT_AMOUNT_PER_COLONY; i++) {
            for(int colonyID = 0; colonyID < COLONY_AMOUNT; colonyID++) {
                Location spawnLocation = getAntHill(colonyID).getRandomSpawnLocation();
                boolean gotLocation = false;

                while (!gotLocation) {
                    if(!getField(spawnLocation).isEmpty()){
                        if(!getField(spawnLocation).get(0).isStackable()){
                            spawnLocation = getAntHill(colonyID).getRandomSpawnLocation();
                            continue;
                        }
                    }
                    gotLocation = true;
                }

                Ant ant = new Ant(spawnLocation, this, colonyID);
                addElementToMap(ant);
                addAntToColony(ant, colonyID);
                allAnts.add(ant);
            }
        }
    }

    //TODO Wenn zwei Cluster nah beieinander Spawnen, kann es dazu kommen, dass zwei Food Elemente auf einem Feld sind.
    // Sollen diese dann zu einem gemerged werden, oder soll das unterbunden werden damit quasi ein größerer Cluster entsteht?
    private void spawnFood(){
        int randomClusterSpots = (int) Math.ceil(X_MAP_SIZE / 17.0);

        for(int i = 0; i < randomClusterSpots; i++){
            int clusterSize = new Random().nextInt(0, (int)(X_MAP_SIZE * 1.25));
            Random rand = new Random();
            Location clusterLocation = new Location(rand.nextInt(1,X_MAP_SIZE-1), rand.nextInt(1,Y_MAP_SIZE-1));
            ArrayList<Location> cluster = buildCluster(clusterLocation, clusterSize);
            cluster.forEach(coord -> {
                Food food = new Food(coord, rand.nextInt(1, Food.MAX_FOOD_STACK_SIZE+1));
                addElementToMap(food);
                foodList.add(food);
            });
        }
    }

    /**
     * Creates a cluster structure around the given location.
     * The cluster size determines the total number of locations in the cluster.
     * The cluster size is dependent on the map size
     * @return All locations of the cluster
     */
    private ArrayList<Location> buildCluster(Location location, int clusterSize) {
        ArrayList<Location> cluster = new ArrayList<>();
        Set<Location> clusterSet = new HashSet<>();

        // Add the initial location to the cluster
        if (!isLocationBorder(location)) {
            cluster.add(location);
            clusterSet.add(location);
        }

        // Keep track of potential locations to expand from
        ArrayList<Location> candidates = new ArrayList<>();
        if (!cluster.isEmpty()) {
            candidates.add(location);
        }

        // Continue adding locations until the desired size is reached or no more candidates are available
        while (cluster.size() < clusterSize && !candidates.isEmpty()) {
            // Pick a random location from the current candidates to expand from
            Location currentLocation = candidates.remove(random.nextInt(candidates.size()));
            List<Location> neighborList = getLocationList(currentLocation);
            Collections.shuffle(neighborList);

            for (Location neighbor : neighborList) {
                // Check if the neighbor is a valid location and not already in the cluster
                if (neighbor.getXCoordinate() > 0 && neighbor.getXCoordinate() < X_MAP_SIZE - 1 &&
                    neighbor.getYCoordinate() > 0 && neighbor.getYCoordinate() < Y_MAP_SIZE - 1 &&
                    !isLocationBorder(neighbor) && !clusterSet.contains(neighbor)
                ) {
                    cluster.add(neighbor);
                    clusterSet.add(neighbor);
                    candidates.add(neighbor); // Add the new location as a candidate for further expansion

                    // If the cluster is now the correct size, we are done
                    if (cluster.size() >= clusterSize) {
                        break;
                    }
                }
            }
        }
        return cluster;
    }

    /**
     * @return all neighboring locations of a given location
     * */
    private static List<Location> getLocationList(Location currentLocation) {
        int x = currentLocation.getXCoordinate();
        int y = currentLocation.getYCoordinate();

        // Check the four cardinal neighbors (up, down, left, right)
        Location[] neighbors = {
            new Location(x + 1, y),
            new Location(x - 1, y),
            new Location(x, y + 1),
            new Location(x, y - 1)
        };

        // Shuffle the neighbors to add some randomness to the cluster shape
        return Arrays.asList(neighbors);
    }

    private boolean isLocationBorder(Location location){
        if(getField(location).isEmpty()){
            return false;
        }
        return getField(location).get(0) instanceof Border;
    }

    private void spawnObstacle(){
        int mapSize = X_MAP_SIZE * Y_MAP_SIZE;
        for(int i = 0; i < new Random().nextInt(mapSize/200, mapSize/150+1); i++) {
            Location spawnLocation = new Location(new Random().nextInt(X_MAP_SIZE), new Random().nextInt(Y_MAP_SIZE));
            while(!getField(spawnLocation).isEmpty()){
                spawnLocation = new Location(new Random().nextInt(X_MAP_SIZE), new Random().nextInt(Y_MAP_SIZE));
            }
            Obstacle obstacle = new Obstacle(spawnLocation);
            addElementToMap(obstacle);
        }
    }

    /**
     * Anthills are spawned in different quadrants. Anthills only spawn in places where there are no obstacles directly
     * around them.
     * */
    private void spawnAntHills() {
        int[] quadrants = getRandomQuadrants();
        Random random = new Random();

        Location[] antHillLocations = new Location[2];

        for (int i = 0; i < quadrants.length; i++) {
            int quadrant = quadrants[i];

            // Bestimme Startoffsets für X/Y
            int xOffset = (quadrant == 2 || quadrant == 3) ? X_MAP_SIZE / 2 : 0;
            int yOffset = (quadrant == 1 || quadrant == 2) ? Y_MAP_SIZE / 2 : 0;

            int width = X_MAP_SIZE / 2;
            int height = Y_MAP_SIZE / 2;

            Location location;
            do {
                int randomX = random.nextInt(2, width - 2) + xOffset;
                int randomY = random.nextInt(2, height - 2) + yOffset;
                location = new Location(randomX, randomY);
            } while (obstaclesNearLocation(location));

            antHillLocations[i] = location;
        }

        antHillA = new AntHill(antHillLocations[0], COLONY_A_ID, this);
        antHillB = new AntHill(antHillLocations[1], COLONY_B_ID, this);
        addElementToMap(antHillA);
        addElementToMap(antHillB);
    }

    private boolean obstaclesNearLocation(Location location){
        for(int i = location.getXCoordinate() - 1; i <= location.getXCoordinate()+1; i++){
            for(int j =  location.getYCoordinate() - 1; j <= location.getYCoordinate()+1; j++){
                if(!getField(i, j).isEmpty()){
                    if(!getField(i, j).get(0).isStackable()){
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * splits the map into random quadrants in each of which one anthill can spawn
     * */
    private int[] getRandomQuadrants(){
        int[] quadrants = new int[2];
        Random random = new Random();
        quadrants[0] = random.nextInt(0,4);
        quadrants[1] = random.nextInt(0,4);

        while(quadrants[0] == quadrants[1]){
            if(random.nextInt(2) == 0){
                quadrants[0] = random.nextInt(0,4);
            }else{
                quadrants[1] = random.nextInt(0,4);
            }
        }
        return quadrants;
    }

    public void updateAnts(){
        //Alle Ameisen aus der liste löschen
        for(int i = 0; i < X_MAP_SIZE; i++){
            Arrays.stream(map).forEach(x -> Arrays.stream(x).forEach(list -> {
                list.removeIf(e -> e instanceof Ant);
            }));
        }

        allAnts.forEach(this::addElementToMap);
    }

    public void updateFood(){
        Iterator<Food> iterator = foodList.iterator();
        while (iterator.hasNext()){
            Food food = iterator.next();
            if(food.getFoodAmount() <= 0){
                getField(food.getLocation()).remove(food);
                iterator.remove();
            }
        }
    }

    public void cleanupTask(){
        getAllAnts().forEach(Ant::resetHasMoved);
    }

    public void ageAnts(){
        Iterator<Ant> iterator = allAnts.iterator();
        while (iterator.hasNext()){
            Ant ant = iterator.next();
            ant.setAge(ant.getAge()+1);
            if(ant.getAge() >= ant.getCalculatedDeathAge()){
                int colonyId = ant.getColonyID();
                if(colonyId == 0){
                    antColonyA.remove(ant);
                }else{
                    antColonyB.remove(ant);
                }
                iterator.remove();
            }
        }
    }

    public void starveAntQueens(){
        //System.out.println("A:"+antHillA.getAntQueen().getHealth() + " Size:"+antColonyA.size());
        //System.out.println("B:"+antHillB.getAntQueen().getHealth() + " Size:"+antColonyB.size());
        antHillA.getAntQueen().starve();
        antHillB.getAntQueen().starve();
    }

    public void updatePheromones(){
        MapIterator<Integer, Pheromone> iterator = pheromones.mapIterator();
        while(iterator.hasNext()){
            iterator.next();
            Pheromone currPheromone = iterator.getValue();
            currPheromone.dilute();
            if(currPheromone.getCurrentIntensity() <= 0){
                removeElement(currPheromone);
                iterator.remove();
            }
        }
    }

    public ArrayList<Ant> getAntColonyA() {
        return antColonyA;
    }

    public ArrayList<Ant> getAntColonyB() {
        return antColonyB;
    }

    //TODO kann man 100% schöner machen hab aber kb gerade
    /**
     * adds the newly hatched ants to the map
     * */
    public void updateAntHills(){
        List<Ant> newAntsA = antHillA.update();
        List<Ant> newAntsB = antHillB.update();
        newAntsA.forEach(this::addElementToMap);
        newAntsB.forEach(this::addElementToMap);
        newAntsA.forEach(ant -> addAntToColony(ant, COLONY_A_ID));
        newAntsB.forEach(ant -> addAntToColony(ant, COLONY_B_ID));
        allAnts.addAll(newAntsA);
        allAnts.addAll(newAntsB);
    }

    public ArrayList<Ant> getAllAnts() {
        return allAnts;
    }
    public int getX_MAP_SIZE() {
        return X_MAP_SIZE;
    }

    public int getY_MAP_SIZE() {
        return Y_MAP_SIZE;
    }
    public AntHill getAntHill(int colonyID){
        if(colonyID == COLONY_A_ID){
            return antHillA;
        }else{
            return antHillB;
        }
    }

    private void addAntToColony(Ant ant, int colonyID){
        if(colonyID == COLONY_A_ID){
            antColonyA.add(ant);
        }else{
            antColonyB.add(ant);
        }
    }

    private void removeElement(Pheromone element){
        getField(element.getLocation()).remove(element);
    }

    public MultiValuedMap<Integer, Pheromone> getPheromoneTraces(){
        return pheromones;
    }

}
