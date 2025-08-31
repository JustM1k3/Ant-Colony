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
    private final Hivemind colonyTwo;
    private MapView mapView;

    public GameController(Map map){ //TODO add mapView to constructor
        this.map = map;
        colonyOne = new SoftwareAgent1(map.getAntColonyA(), map.getAntHill(0).getAntQueen());
        colonyTwo = new SoftwareAgent2(map.getAntColonyB(), map.getAntHill(1).getAntQueen());
    }

    public void executeNextRound(){
        colonyOne.executeBehaviour();
        colonyTwo.executeBehaviour();
        map.updateAnts();
        map.updatePheromones();
        map.updateAntHills();
        map.updateFood();
        currentRound++;
        checkGameState();
        map.ageAnts();
        map.starveAntQueens();
        map.cleanupTask();
    }
    //TODO coolere gameOVer logik
    private void checkGameState(){
        if(currentRound == MAX_ROUND_COUNT){
            gameOver = true;
        }
        if((map.getAntHill(0).getAntQueen().getHealth() <= 0 && map.getAntColonyA().isEmpty()) ||
            (map.getAntHill(1).getAntQueen().getHealth() <= 0 && map.getAntColonyB().isEmpty())){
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
