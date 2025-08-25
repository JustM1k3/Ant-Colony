package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.AntQueen;
import io.github.antcolony.model.Direction;
import java.util.List;


public class SoftwareAgent2 extends Hivemind{

    public SoftwareAgent2(List<Ant> antList, AntQueen queen) {
        super(antList, queen);
    }

    @Override
    public void antBehaviour(Ant ant) {
        ant.moveInDirection(Direction.UP);

    }

    @Override
    public void queenBehaviour() {

    }

}

