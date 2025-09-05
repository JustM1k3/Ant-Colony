package io.github.antcolony.controller;

import com.badlogic.gdx.Game;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.controller.GameScreen;
import io.github.antcolony.controller.Settings;
import io.github.antcolony.model.Map;
import io.github.antcolony.view.MapView;
import io.github.antcolony.view.StartView;


public class MainGame extends Game {

    @Override
    public void create() {
        Settings.setDifficulty(Settings.Difficulty.EASY);
        Settings.setGameSpeed(Settings.Speed.NORMAL);
        setScreen(new StartView(this));
    }

    public void startGame() {
        GameController controller = new GameController(new Map(200, 200, false));
        MapView view = new MapView(controller);

        GameScreen screen = new GameScreen(controller, view,this);
        setScreen(screen);
    }

}
