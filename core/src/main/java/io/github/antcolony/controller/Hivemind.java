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

    public abstract void antBehaviour(Ant ant);
    public abstract void queenBehaviour(AntQueen antQueen);
}
