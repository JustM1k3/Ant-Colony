package io.github.antcolony.model;

public class Border extends GameElement{
    private static final boolean IS_BORDER_STACKABLE = false;

    private static final int VISUAL_PRIORITY = 500;
    public Border(Location spawnLocation) {
        super(VISUAL_PRIORITY, spawnLocation, IS_BORDER_STACKABLE);
    }
}
