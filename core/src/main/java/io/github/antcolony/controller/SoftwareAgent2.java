package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.Direction;
import io.github.antcolony.model.GameElement;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class SoftwareAgent2 extends Hivemind{


    public SoftwareAgent2(List<Ant> antList) {
        super(antList);
    }

    @Override
    public void antBehaviour() {
        Random random = new Random();
        List<Direction> directions = Arrays.asList(Direction.values());
        ants.forEach(ant -> {
            // Wähle zufällige Richtung
            Direction randomDirection = directions.get(random.nextInt(directions.size()));
            //ant.getSurroundings(); //TODO fixen dass man getSur() auch nach move aufrufen kann loc der ameise wird aktualisiert, das map array jedoch noch nicht => führt dazu dass ameise nicht in der mitte der surroundings ist
            // Bewegung in zufälliger Richtung
            ant.moveInDirection(randomDirection);

            try{
                ant.createNewPheromoneTrace(12);
            }catch (Exception e){

            }

//            ant.addPheromone(12);
//            List<GameElement>[][] surroundings = ant.getSurroundings();
//            if(!ant.getSurroundings(Direction.DOWN).isEmpty()){
//                if(!ant.getSurroundings(Direction.DOWN).get(0).isStackable()){
//                    if(!ant.getSurroundings(Direction.RIGHT).isEmpty()){
//                        if(!ant.getSurroundings(Direction.LEFT).isEmpty()){
//                            ant.moveInDirection(Direction.UP);
//                        }
//                        ant.moveInDirection(Direction.LEFT);
//                    }
//                    ant.moveInDirection(Direction.RIGHT);
//                }
//            }
//
//            ant.moveInDirection(Direction.LEFT);
            // Debug-Ausgabe
            //System.out.println("Ameise bewegt sich nach " + randomDirection);
            //System.out.println("Location: x:" + ant.getLocation().getXCoordinate() +
            //    " y:" + ant.getLocation().getYCoordinate());

        });
    }

}

