package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;
import io.github.antcolony.model.AntQueen;

import java.util.List;

public abstract class Hivemind {

    List<Ant> ants;
    AntQueen queen;

    public Hivemind(List<Ant> antList, AntQueen queen){
        ants = antList;
        this.queen = queen;
    }

    public final void executeBehaviour() {
        ants.forEach(this::antBehaviour);
        queenBehaviour(queen);
    }

    /**
     * the implementation of this method contains the behaviour
     * that will be executed by each ant every round
     * */
    public abstract void antBehaviour(Ant ant);

    /**
     * the implementation of this method contains the behaviour
     * that will be executed by the antQueen every round
     * */
    public abstract void queenBehaviour(AntQueen antQueen);
}
