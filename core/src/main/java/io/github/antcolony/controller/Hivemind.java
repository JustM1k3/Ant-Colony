package io.github.antcolony.controller;

import io.github.antcolony.model.Ant;

import java.util.List;

public abstract class Hivemind {

    List<Ant> ants;

    public Hivemind(List<Ant> antList){
        ants = antList;
    }

    public final void executeBehaviour() {
        antBehaviour();
    }

    public abstract void antBehaviour();

}
