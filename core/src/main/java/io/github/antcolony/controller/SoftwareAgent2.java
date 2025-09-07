package io.github.antcolony.controller;

import io.github.antcolony.exceptions.TraceDoesNotExistException;
import io.github.antcolony.model.*;
import java.util.*;


public class SoftwareAgent2 extends Hivemind{
    Random random = new Random();

    public SoftwareAgent2(List<Ant> antList, AntQueen queen) {
        super(antList, queen);
    }

    public enum memory {
        INIT, SCOUTING, CARRY_BACK, AT_BORDER, SEES_FOOD, FOLLOW_PHEROMONE, CREATE_TRACE, RETURN_HOME
    }

    @Override
    public void antBehaviour(Ant ant) {
        switch (memory.values()[ant.getMemory()[0]]){
            case INIT:
                initBehaviour(ant);
                break;
            case SCOUTING:
                scoutingBehaviour(ant);
            break;
            case AT_BORDER:
                atBorderBehaviour(ant);
            break;
            case SEES_FOOD:
                seesFoodBehaviour(ant);
            break;
            case CREATE_TRACE:
                createTrace(ant);
                break;
            case CARRY_BACK:
                carryBackBehaviour(ant);
            break;
            case FOLLOW_PHEROMONE:
                followPheromoneBehaviour(ant);
                break;
            case RETURN_HOME:
                returnHomeBehaviour(ant);
                break;
            default:
                break;
        }
    }
    @Override
    public void queenBehaviour(AntQueen queen) {
        if(queen.getHealth() > Settings.getQueenMaxHP() * 0.7){
            queen.produceEggs(1);
        }else{
            queen.eat(5);
        }
    }

    private boolean doesAntSeeFood(Ant ant) {
        for(int i = 0; i < ant.getSurroundings().length; i++){
            for(int j = 0; j < ant.getSurroundings().length; j++){
                if(!ant.getSurroundings()[i][j].isEmpty()){
                    if(ant.getSurroundings()[i][j].get(0) instanceof Food){
                        ant.getMemory()[0] = memory.SEES_FOOD.ordinal();
                        return true;
                    }
                }
            }
        }
        return false;
    }
    private void moveInRandomDirection(Ant ant){
        ant.moveInDirection(Direction.values()[random.nextInt(Direction.values().length)]);
    }
    private void initBehaviour(Ant ant){
        ant.getMemory()[0] = memory.SCOUTING.ordinal();
        int scoutingDirection = random.nextInt(4);
        ant.getMemory()[1] = scoutingDirection;
        lookForPheromones(ant);
    }

    private void scoutingBehaviour(Ant ant){
        int spread = random.nextInt(100);
        //spread ants out
        if(spread < 80) {
            ant.moveInDirection(Direction.values()[ant.getMemory()[1]]);
            moveInRandomDirection(ant);
        } else{
            moveInRandomDirection(ant);
        }
        //set behaviour to border behaviour
        if(!ant.getSurroundings(Surrounding.values()[ant.getMemory()[1]]).isEmpty()) {
            if (ant.getSurroundings(Surrounding.values()[ant.getMemory()[1]]).get(0) instanceof Border) {
                ant.getMemory()[0] = memory.AT_BORDER.ordinal();
            }
        }
        //ant sees food
        if (doesAntSeeFood(ant)) return;

        lookForPheromones(ant);
    }

    private void lookForPheromones(Ant ant){
        for(int i = 0; i < ant.getSurroundingPheromones().length; i++){
            for(int j = 0; j < ant.getSurroundingPheromones().length; j++){
                if(!ant.getSurroundingPheromones()[i][j].isEmpty()){
                    ant.getMemory()[0] = memory.FOLLOW_PHEROMONE.ordinal();
                    return;
                }
            }
        }
    }

    private void createTrace(Ant ant){
        int traceId = ant.createNewPheromoneTrace();
        ant.getMemory()[2] = traceId;
        ant.addPheromone(traceId);
        ant.getMemory()[0] = memory.CARRY_BACK.ordinal();
        ant.moveToward(ant.getAntHillLocation());
        moveInRandomDirection(ant);
    }

    private void atBorderBehaviour(Ant ant){
        if(random.nextInt(2) == 0) {
            int newScoutingDirection = random.nextInt(4);
            ant.getMemory()[1] = newScoutingDirection;
            ant.getMemory()[0] = memory.SCOUTING.ordinal();
        }else{
            ant.moveToward(ant.getAntHillLocation());
            ant.getMemory()[0] = memory.RETURN_HOME.ordinal();
        }
        lookForPheromones(ant);
    }

    private void seesFoodBehaviour(Ant ant){
        for(int i = 0; i < ant.getSurroundings().length; i++){
            for(int j = 0; j < ant.getSurroundings().length; j++){
                if(!ant.getSurroundings()[i][j].isEmpty()){
                    if(ant.getSurroundings()[i][j].get(0) instanceof Food){
                        Food food = (Food) ant.getSurroundings()[i][j].get(0);
                        Location foodLocation = new Location(food.getLocation());
                        ant.moveToward(foodLocation);
                        moveInRandomDirection(ant);
                        ant.pickUpFood(food);
                        ant.getMemory()[0] = memory.CREATE_TRACE.ordinal();
                        return;
                    }
                }
            }
        }
        ant.getMemory()[0] = memory.SCOUTING.ordinal();
    }

    private void returnHomeBehaviour(Ant ant){
        ant.moveToward(ant.getAntHillLocation());
        moveInRandomDirection(ant);
        for(int i = 0; i < ant.getSurroundings().length; i++){
            for(int j = 0; j < ant.getSurroundings().length; j++){
                if(!ant.getSurroundings()[i][j].isEmpty()){
                    if(ant.getLocation().getDistance(ant.getAntHillLocation()) == 0){
                        ant.addPheromone(ant.createNewPheromoneTrace());
                        ant.getMemory()[0] = memory.SCOUTING.ordinal();
                        int scoutingDirection = random.nextInt(4);
                        ant.getMemory()[1] = scoutingDirection;
                    }
                }
            }
        }
        lookForPheromones(ant);
    }

    private void carryBackBehaviour(Ant ant){
        tryToPlacePheromone(ant);
        ant.moveToward(ant.getAntHillLocation());
        moveInRandomDirection(ant);
        //is ant at antHill?
        for(int i = 0; i < ant.getSurroundings().length; i++){
            for(int j = 0; j < ant.getSurroundings().length; j++){
                if(!ant.getSurroundings()[i][j].isEmpty()){
                    if(ant.getSurroundings()[i][j].get(0) instanceof AntHill){
                        if(ant.depositFood()){
                            tryToPlacePheromone(ant);
                            ant.getMemory()[0] = memory.FOLLOW_PHEROMONE.ordinal();
                        }
                    }
                }
            }
        }
    }

    private void tryToPlacePheromone(Ant ant){
        try{
            ant.addPheromone(ant.getMemory()[2]);
        }catch (TraceDoesNotExistException e){
            int newTraceId = ant.createNewPheromoneTrace();
            ant.addPheromone(newTraceId);
        }
    }

    private void followPheromoneBehaviour(Ant ant){

        if (doesAntSeeFood(ant)) return;
        LinkedList<Pheromone> closePheromones = new LinkedList<>();
        for(int i = 0; i < ant.getSurroundingPheromones().length; i++){
            for(int j = 0; j < ant.getSurroundingPheromones().length; j++){
                if(!ant.getSurroundingPheromones()[i][j].isEmpty()){
                    closePheromones.add(ant.getSurroundingPheromones()[i][j].get(0));
                }
            }
        }

        if(closePheromones.stream().filter(p -> p.getLocation().getDistance(ant.getLocation()) == 0).toArray().length > 0){
            if(random.nextInt(3) != 2) {
                closePheromones.removeIf(p -> p.getLocation().getDistance(ant.getLocation()) != 0);
            }
        }
        if(closePheromones.isEmpty()){
            ant.getMemory()[0] = memory.SCOUTING.ordinal();
            return;
        }

        closePheromones.sort(Comparator.comparingInt(p -> p.getLocation().getDistance(ant.getAntHillLocation())));
        Pheromone farthestPheromone = closePheromones.getLast();
        if(farthestPheromone.getLocation().getDistance(ant.getAntHillLocation()) <= ant.getLocation().getDistance(ant.getAntHillLocation())){
            ant.getMemory()[1] = random.nextInt(Direction.values().length);
            ant.getMemory()[0] = memory.SCOUTING.ordinal();
            return;
        }

        if(ant.getMemory()[5] != -1){
            if(ant.getSurroundings(Surrounding.values()[ant.getMemory()[5]]).stream().filter(gameElement -> gameElement instanceof Pheromone).toArray().length != 0){
                ant.moveInDirection(Direction.values()[ant.getMemory()[5]]);
            }
        }

        try {
            ant.getMemory()[5] = ant.moveToward(farthestPheromone.getLocation()).ordinal();
        }catch (NullPointerException e){
            ant.getMemory()[5] = -1;
            ant.moveToward(farthestPheromone.getLocation());
        }finally {
            moveInRandomDirection(ant);
        }
    }
}

