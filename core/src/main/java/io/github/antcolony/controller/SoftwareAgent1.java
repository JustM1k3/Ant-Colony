package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.Direction;

import java.util.List;

public class SoftwareAgent1 extends Hivemind{


    public SoftwareAgent1(List<Ant> antList) {
        super(antList);
    }

    @Override
    public void antBehaviour() {
        ants.forEach(ant -> {
                ant.moveInDirection(Direction.UP);
                ant.moveInDirection(Direction.UP);
                ant.moveInDirection(Direction.UP);
                System.out.println("Location: x:" + ant.getLocation().getxCoordinate() + " y:" + ant.getLocation().getyCoordinate());
            }
            );
    }

}