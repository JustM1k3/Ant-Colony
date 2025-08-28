package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.AntQueen;
import io.github.antcolony.model.Direction;
import io.github.antcolony.model.GameElement;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class SoftwareAgent1 extends Hivemind{


    public SoftwareAgent1(List<Ant> antList, AntQueen queen) {
        super(antList,queen );
    }

    @Override
    public void antBehaviour(Ant ant) {
        Random random = new Random();
        List<Direction> directions = Arrays.asList(Direction.values());

            // Wähle zufällige Richtung
            Direction randomDirection = directions.get(random.nextInt(directions.size()));
            //ant.getSurroundings(); //TODO fixen dass man getSur() auch nach move aufrufen kann loc der ameise wird aktualisiert, das map array jedoch noch nicht => führt dazu dass ameise nicht in der mitte der surroundings ist
            // Bewegung in zufälliger Richtung
            ant.moveInDirection(randomDirection);

            try{
                ant.createNewPheromoneTrace(12);
            }catch (Exception e){
            }
            /*ant.addPheromone(12);
            List<GameElement>[][] surroundings = ant.getSurroundings();
            if(!ant.getSurroundings(Direction.DOWN).isEmpty()){
                if(!ant.getSurroundings(Direction.DOWN).get(0).isStackable()){
                    if(!ant.getSurroundings(Direction.RIGHT).isEmpty()){
                        if(!ant.getSurroundings(Direction.LEFT).isEmpty()){
                            ant.moveInDirection(Direction.UP);
                        }
                        ant.moveInDirection(Direction.LEFT);
                    }
                    ant.moveInDirection(Direction.RIGHT);
                }
            }

            ant.moveInDirection(Direction.DOWN);
            // Debug-Ausgabe
            //System.out.println("Ameise bewegt sich nach " + randomDirection);
            //System.out.println("Location: x:" + ant.getLocation().getXCoordinate() +
            //    " y:" + ant.getLocation().getYCoordinate());
     */

    }

    @Override
    public void queenBehaviour(AntQueen queen) {

    }

}
