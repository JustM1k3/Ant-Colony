package io.github.antcolony.controller;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import io.github.antcolony.model.Settings;
import io.github.antcolony.model.Map;
import io.github.antcolony.view.GameScreen;
import io.github.antcolony.view.MapView;
import io.github.antcolony.view.StartView;

public class MainGame extends Game {
    private GameController controller;
    @Override
    public void create() {
        Settings.setDifficulty(Settings.Difficulty.EASY);
        Settings.setGameSpeed(Settings.Speed.NORMAL);
        setScreen(new StartView(this));
    }

    public void startGame() {
        controller = new GameController(new Map(200, 200, false));

        MapView view = new MapView(this);
        GameScreen screen = new GameScreen(view,this);
        setScreen(screen);
    }

    public GameController getController(){
        return controller;
    }

}
