package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.Map;
import io.github.antcolony.view.MapView;

import java.util.ArrayList;

public class GameController {
    private static final int MAX_ROUND_COUNT = 20;
    private Map map;
    private MapView mapView;
    private boolean gameOver = false;
    private int currentRound = 0;
    private final Hivemind colonyOne;

    public GameController(Map map){ //TODO add mapView to constructor
        this.map = map;
        //this.mapView = mapView;
        colonyOne = new SoftwareAgent1(map.getAnts());
    }

    public void startGame(){
        gameLoop();
    }
    private void gameLoop(){
        while(!gameOver){
            colonyOne.executeBehaviour();

            currentRound++;
            checkGameState();
            cleanupTask();
        }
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
}
