package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.Direction;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class SoftwareAgent1 extends Hivemind{


    public SoftwareAgent1(List<Ant> antList) {
        super(antList);
    }

    @Override
    public void antBehaviour() {
        Random random = new Random();
        List<Direction> directions = Arrays.asList(Direction.values());

        ants.forEach(ant -> {
            // Wähle zufällige Richtung
            Direction randomDirection = directions.get(random.nextInt(directions.size()));

            // Bewegung in zufälliger Richtung
            ant.moveInDirection(randomDirection);

            // Debug-Ausgabe
            System.out.println("Ameise bewegt sich nach " + randomDirection);
            System.out.println("Location: x:" + ant.getLocation().getxCoordinate() +
                " y:" + ant.getLocation().getyCoordinate());
        });
    }

}