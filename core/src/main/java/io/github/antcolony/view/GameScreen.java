package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.controller.MainGame;
import io.github.antcolony.model.Settings;
import io.github.antcolony.model.Statistics;
import io.github.antcolony.view.GameOverView;
import io.github.antcolony.view.MapView;
import io.github.antcolony.view.SettingsView;

public class GameScreen implements Screen {

    private final MainGame game;
    private final GameController controller;
    private final MapView view;
    private final Statistics statsA;
    private final Statistics statsB;

    private boolean inputEnabled = true;
    private static boolean settingsOpen = false;
    private float timeSinceLastUpdate = 0;
    private float UPDATE_INTERVAL;

    public GameScreen(GameController controller, MapView view, MainGame game, Statistics statsA, Statistics statsB) {
        this.controller = controller;
        this.view = view;
        this.game = game;
        this.statsA = statsA;
        this.statsB = statsB;
        this.UPDATE_INTERVAL = Settings.getGameSpeed();
        view.create();
    }

    public GameScreen(GameController controller, MapView view, MainGame game) {
        this(controller, view, game, new Statistics(0), new Statistics(0));
    }

    public void setInputEnabled(boolean enabled) {
        inputEnabled = enabled;
    }

    @Override
    public void render(float delta) {

        if (controller.isGameOver()) {
            String winnerName = getWinnerName();
            game.setScreen(new GameOverView(
                game,
                winnerName,
                controller.getColonyOneStatistics(),
                controller.getColonyTwoStatistics()
            ));
            return;
        }

        if (inputEnabled) {
            timeSinceLastUpdate += delta;
            UPDATE_INTERVAL = Settings.getGameSpeed();

            if (timeSinceLastUpdate >= UPDATE_INTERVAL) {
                controller.executeNextRound();
                view.updateMap();
                timeSinceLastUpdate = 0;
            }

            if (!settingsOpen && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                settingsOpen = true;
                setInputEnabled(false);
                game.setScreen(new SettingsView(game, this));
            }
        }

        view.render();
    }

    private String getWinnerName() {
        int roundsA = controller.getColonyOneStatistics().getRoundsSurvived();
        int roundsB = controller.getColonyTwoStatistics().getRoundsSurvived();

        if (roundsA > roundsB) return "Colony A";
        else if (roundsB > roundsA) return "Colony B";
        else return "Unentschieden";
    }

    public GameController getController() {
        return controller;
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { view.dispose(); }

    public static void resetSettingsOpen(){
        settingsOpen = false;
    }
}
