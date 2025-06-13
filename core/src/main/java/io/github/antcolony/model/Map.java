package io.github.antcolony.model;
import io.github.antcolony.exceptions.MapOutOfBoundsException;

import java.util.ArrayList;

public class Map {
    private final int X_MAP_SIZE;
    private final int Y_MAP_SIZE;
    private final ArrayList<GameElement>[][] map;
    private final ArrayList<Ant> ants = new ArrayList<>();

    @SuppressWarnings("unchecked")
    public Map(int xSize, int ySize){
        X_MAP_SIZE = xSize;
        Y_MAP_SIZE = ySize;
        map = new ArrayList[X_MAP_SIZE][Y_MAP_SIZE];
        initializeMap();
        spawnGameElements();
    }

    public ArrayList<GameElement> getField(Location location) throws MapOutOfBoundsException {
        if(location.getyCoordinate() < 0 || location.getxCoordinate() < 0 ||
            location.getyCoordinate() >= Y_MAP_SIZE || location.getxCoordinate() >= X_MAP_SIZE){
            throw new MapOutOfBoundsException();
        }
        return map[location.getxCoordinate()][location.getyCoordinate()];
    }

    private void initializeMap(){
        for(int i = 0; i < X_MAP_SIZE; i++){
            for(int j = 0; j < Y_MAP_SIZE; j++){
                map[i][j] = new ArrayList<GameElement>();
            }
        }
    }

    private void spawnGameElements(){
        Ant testAnt = new Ant(new Location(X_MAP_SIZE-1,Y_MAP_SIZE-1), this, 0);
        map[X_MAP_SIZE-1][Y_MAP_SIZE-1].add(testAnt);
        ants.add(testAnt);
    }

    public ArrayList<Ant> getAnts() {
        return ants;
    }
}
