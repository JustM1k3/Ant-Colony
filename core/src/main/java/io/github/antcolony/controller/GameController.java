package io.github.antcolony.controller;

import io.github.antcolony.model.Map;
import io.github.antcolony.view.MapView;

import java.util.ArrayList;

public class GameController {
    private static final int MAX_ROUND_COUNT = 5000;
    private final Map map;
    //private MapView mapView;
    private boolean gameOver = false;
    private int currentRound = 0;
    private final Hivemind colonyOne;
    private final Hivemind colonyTwo;
    private final Statistics colonyOneStatistics;
    private final Statistics colonyTwoStatistics;
    private MapView mapView;

    public GameController(Map map){ //TODO add mapView to constructor
        this.map = map;
        colonyOne = new SoftwareAgent1(map.getAntColonyA(), map.getAntHill(0).getAntQueen());
        colonyTwo = new SoftwareAgent2(map.getAntColonyB(), map.getAntHill(1).getAntQueen());
        colonyOneStatistics = new Statistics(0);
        colonyTwoStatistics = new Statistics(1);
    }

    /**
     * calculates behaviour of all GameElements
     * */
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

    /**
     * ends game if MAX_ROUND_COUNT was reached or all colonies are dead,
     * additionally tracks the round in which each colony dies
     * */
    private void checkGameState(){
        //colony one dies
        if(map.getAntHill(0).getAntQueen().getHealth() <= 0
            && map.getAntColonyA().isEmpty()
            && colonyOneStatistics.getRoundsSurvived() == 0){
            colonyOneStatistics.setRoundsSurvived(currentRound);
        }
        //colony two dies
        if(map.getAntHill(1).getAntQueen().getHealth() <= 0
            && map.getAntColonyB().isEmpty()
            && colonyTwoStatistics.getRoundsSurvived() == 0){
            colonyTwoStatistics.setRoundsSurvived(currentRound);
        }
        //last round reached
        if(currentRound == MAX_ROUND_COUNT){
            if(colonyOneStatistics.getRoundsSurvived() == 0){
                colonyOneStatistics.setRoundsSurvived(currentRound);
            }
            if(colonyTwoStatistics.getRoundsSurvived() == 0){
                colonyTwoStatistics.setRoundsSurvived(currentRound);
            }
            gameOver = true;
            updateStatistics();
            System.out.println(colonyOneStatistics + "\n" + colonyTwoStatistics);
        }
        //both colonies are dead
        if((map.getAntHill(0).getAntQueen().getHealth() <= 0 && map.getAntColonyA().isEmpty()) &&
            (map.getAntHill(1).getAntQueen().getHealth() <= 0 && map.getAntColonyB().isEmpty())){
            gameOver = true;
            updateStatistics();
            System.out.println(colonyOneStatistics + "\n" + colonyTwoStatistics);
        }
    }

    public MapView createMapView(){
        mapView = new MapView(map);
        return mapView;
    }

    public MapView getMapView(){
        return mapView;
    }

    public int getCurrentRound(){
        return currentRound;
    }

    private void updateStatistics(){
        colonyOneStatistics.setTotalFoodCollected(map.getAntHill(0).getTotalFoodCollected());
        colonyTwoStatistics.setTotalFoodCollected(map.getAntHill(1).getTotalFoodCollected());
        colonyOneStatistics.setTotalAntAmount(Settings.getInitialAntAmountPerColony() + map.getAntHill(0).getTotalAntsHatched());
        colonyTwoStatistics.setTotalAntAmount(Settings.getInitialAntAmountPerColony() + map.getAntHill(1).getTotalAntsHatched());
        colonyOneStatistics.setTotalAntsHatched(map.getAntHill(0).getTotalAntsHatched());
        colonyTwoStatistics.setTotalAntsHatched(map.getAntHill(1).getTotalAntsHatched());
        colonyOneStatistics.setRemainingAnts(map.getAntColonyA().size());
        colonyTwoStatistics.setRemainingAnts(map.getAntColonyB().size());
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public Statistics getColonyOneStatistics() {
        return colonyOneStatistics;
    }

    public Statistics getColonyTwoStatistics() {
        return colonyTwoStatistics;
    }

}
