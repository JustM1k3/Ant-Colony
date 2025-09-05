package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import io.github.antcolony.controller.MainGame;
import io.github.antcolony.model.Settings;

public class GameScreen implements Screen {

    private final MainGame game;
    private final MapView view;
    private boolean inputEnabled = true;
    private static boolean settingsOpen = false;
    private float timeSinceLastUpdate = 0;
    private float UPDATE_INTERVAL;

    public GameScreen(MapView view, MainGame game) {
        this.view = view;
        this.game = game;
        this.UPDATE_INTERVAL = Settings.getGameSpeed();
        view.create();
    }

    public void setInputEnabled(boolean enabled) {
        inputEnabled = enabled;
    }

    @Override
    public void render(float delta) {
        if (game.getController().isGameOver()) {
            String winnerName = getWinnerName();
            game.setScreen(new GameOverView(
                this,
                winnerName,
                game.getController().getColonyOneStatistics(),
                game.getController().getColonyTwoStatistics()
            ));
            return;
        }

        if (inputEnabled) {
            timeSinceLastUpdate += delta;
            UPDATE_INTERVAL = Settings.getGameSpeed();

            if (timeSinceLastUpdate >= UPDATE_INTERVAL) {
                game.getController().executeNextRound();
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
        int roundsA = game.getController().getColonyOneStatistics().getRoundsSurvived();
        int roundsB = game.getController().getColonyTwoStatistics().getRoundsSurvived();

        if (roundsA > roundsB) return "Colony A";
        else if (roundsB > roundsA) return "Colony B";
        else return "Unentschieden";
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
    public MainGame getMainGame(){
        return game;
    }
}
