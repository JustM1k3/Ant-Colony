package io.github.antcolony;

import com.badlogic.gdx.Game;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.controller.GameScreen;
import io.github.antcolony.controller.Settings;
import io.github.antcolony.controller.Statistics;
import io.github.antcolony.model.Map;
import io.github.antcolony.view.MapView;
import io.github.antcolony.view.StartScreen;


public class MainGame extends Game {

    @Override
    public void create() {
        setScreen(new StartScreen(this));
    }

    public void startGame(Settings.Difficulty difficulty, Settings.Speed gameSpeed) {

        Settings.setDifficulty(difficulty);
        Settings.setGameSpeed(gameSpeed);

        Map model = new Map(200, 200, false);
        GameController controller = new GameController(model);
        MapView view = new MapView(model);

        GameScreen screen = new GameScreen(controller, view,this);
        setScreen(screen);
    }

}
