package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.AntQueen;
import io.github.antcolony.model.Direction;
import java.util.List;
import java.util.Random;


public class SoftwareAgent2 extends Hivemind{
    Random random = new Random();

    public SoftwareAgent2(List<Ant> antList, AntQueen queen) {
        super(antList, queen);
    }

    public enum memory {
        INIT, SCOUTING, CARRYING_BACK
    }

    @Override
    public void antBehaviour(Ant ant) {
        if(ant.getMemory()[0] == memory.INIT.ordinal()){
            ant.getMemory()[0] = memory.SCOUTING.ordinal();
            int scoutingDirection = random.nextInt(4);
            ant.getMemory()[1] = scoutingDirection;
        }
        if(ant.getMemory()[0] == memory.SCOUTING.ordinal()){
            ant.moveInDirection(Direction.values()[ant.getMemory()[1]]);
        }
    }

    @Override
    public void queenBehaviour() {

    }

}

