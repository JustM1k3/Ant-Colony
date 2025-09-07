package io.github.antcolony.view;

import com.badlogic.gdx.Game;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.model.Settings;
import io.github.antcolony.model.Map;

public class MainGame extends Game {
    private GameController controller;

    @Override
    public void create() {
        // Set default settings when the game starts
        Settings.setDifficulty(Settings.Difficulty.EASY);
        Settings.setGameSpeed(Settings.Speed.NORMAL);

        // Show the main menu screen as the entry point
        setScreen(new MenuView(this));
    }

    // Starts a new game session
    public void startGame() {
        controller = new GameController(new Map(200, 200, false));
        GameScreen screen = new GameScreen(this);
        setScreen(screen);
    }

    // Accessor for the active game controller
    public GameController getController() {
        return controller;
    }
}
