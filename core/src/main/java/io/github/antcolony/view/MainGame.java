package io.github.antcolony.view;

import com.badlogic.gdx.Game;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.model.Settings;
import io.github.antcolony.model.Map;
import io.github.antcolony.view.GameScreen;
import io.github.antcolony.view.StartView;

public class MainGame extends Game {
    private GameController controller;
    @Override
    public void create() {
        Settings.setDifficulty(Settings.Difficulty.EASY);
        Settings.setGameSpeed(Settings.Speed.NORMAL);
        setScreen(new StartView(this));
    }

    public void startGame(){
        controller = new GameController(new Map(200,200,false));
        GameScreen screen = new GameScreen(this);
        setScreen(screen);
    }

    public GameController getController(){
        return controller;
    }

}
