package io.github.antcolony.model;

public class Border extends GameElement{
    private static final boolean IS_BORDER_STACKABLE = false;
    public Border(Location spawnLocation) {
        super(spawnLocation, IS_BORDER_STACKABLE);
    }
}
