package io.github.antcolony.model;
import io.github.antcolony.exceptions.MapOutOfBoundsException;

import java.util.ArrayList;

public class Map {
    private final int X_MAP_SIZE;
    private final int Y_MAP_SIZE;

    public Map(int xSize, int ySize){
        X_MAP_SIZE = xSize;
        Y_MAP_SIZE = ySize;
    }

    public ArrayList<GameElement> getField(Location location) throws MapOutOfBoundsException {
        if(location.getyCoordinate() < 0 || location.getxCoordinate() < 0 ||
            location.getyCoordinate() >= Y_MAP_SIZE || location.getxCoordinate() >= X_MAP_SIZE){
            throw new MapOutOfBoundsException();
        }
        return new ArrayList<>();
    }
}
