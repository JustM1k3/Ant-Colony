package io.github.antcolony.controller;

import io.github.antcolony.model.Map;
import io.github.antcolony.view.MapView;

import java.util.ArrayList;

public class GameController {
    private static final int MAX_ROUND_COUNT = 1000;
    private final Map map;
    //private MapView mapView;
    private boolean gameOver = false;
    private int currentRound = 0;
    private final Hivemind colonyOne;
    //private final Hivemind colonyTwo;
    private MapView mapView;

    //TODO zweiten softwareagenten machen
    public GameController(Map map){ //TODO add mapView to constructor
        this.map = map;
        colonyOne = new SoftwareAgent1(map.getAllAnts());
        //colonyTwo = new SoftwareAgent1(map.getAntColonyB());
    }

    public void executeNextRound(){
        colonyOne.executeBehaviour();
        //colonyTwo.executeBehaviour();
        map.updateAnts();
        map.updateFood();
        map.updatePheromones();
        map.updateAntHills();
        currentRound++;
        checkGameState();
        map.cleanupTask();
    }

    private void checkGameState(){
        if(currentRound == MAX_ROUND_COUNT){
            gameOver = true;
        }
    }

    public MapView createMapView(){
        mapView = new MapView(map);
        return mapView;
    }

    public MapView getMapView(){
        return mapView;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
