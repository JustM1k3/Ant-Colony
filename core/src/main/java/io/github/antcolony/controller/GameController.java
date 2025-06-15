package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.Map;
import io.github.antcolony.view.MapView;

import java.util.ArrayList;

public class GameController {
    private static final int MAX_ROUND_COUNT = 2000;
    private Map map;
    //private MapView mapView;
    private boolean gameOver = false;
    private int currentRound = 0;
    private final Hivemind colonyOne;
    private MapView mapView;

    public GameController(Map map){ //TODO add mapView to constructor
        this.map = map;
        colonyOne = new SoftwareAgent1(map.getAnts());
    }

//    public void startGame(){
//        gameLoop();
//    }
//    private void gameLoop(){
//        while(!gameOver){
//            colonyOne.executeBehaviour();
//            currentRound++;
//            checkGameState();
//            cleanupTask();
//        }
//    }

    public void executeNextRound(){
        colonyOne.executeBehaviour();
        map.updateAnts();
        currentRound++;
        checkGameState();
        cleanupTask();
    }

    private void cleanupTask(){
        ArrayList<Ant> ants = map.getAnts();
        ants.forEach(Ant::resetHasMoved);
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
