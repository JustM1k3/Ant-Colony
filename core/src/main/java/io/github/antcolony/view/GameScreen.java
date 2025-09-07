package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import io.github.antcolony.model.Settings;

public class GameScreen implements Screen {

    private final MainGame game;
    private final MapView view;
    private boolean inputEnabled = true;
    private static boolean settingsOpen = false;
    private float timeSinceLastUpdate = 0;
    private float UPDATE_INTERVAL;

    public GameScreen(MainGame game) {
        this.view = new MapView(game);
        this.game = game;
        this.UPDATE_INTERVAL = Settings.getGameSpeed();
        view.create();
    }

    public void setInputEnabled(boolean enabled) {
        inputEnabled = enabled;
    }

    // Main game loop: defines what happens during gameplay
    @Override
    public void render(float delta) {
        // Check if the game is over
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

        // Handle input and game updates
        if (inputEnabled) {
            timeSinceLastUpdate += delta;
            UPDATE_INTERVAL = Settings.getGameSpeed();

            // Execute a round when enough time has passed
            if (timeSinceLastUpdate >= UPDATE_INTERVAL) {
                game.getController().executeNextRound();
                view.updateMap();
                timeSinceLastUpdate = 0;
            }

            // Open settings when ESC is pressed
            if (!settingsOpen && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                settingsOpen = true;
                setInputEnabled(false);
                game.setScreen(new SettingsView(game, this));
            }
        }

        // Render the map view
        view.render();
    }

    // Determine the winner based on survival rounds
    private String getWinnerName() {
        int roundsA = game.getController().getColonyOneStatistics().getRoundsSurvived();
        int roundsB = game.getController().getColonyTwoStatistics().getRoundsSurvived();

        if (roundsA > roundsB) return "Colony A";
        else if (roundsB > roundsA) return "Colony B";
        else return "Draw";
    }

    @Override public void show() {}
    @Override public void resize(int width, int height) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { view.dispose(); }

    // Reset flag when returning from settings
    public static void resetSettingsOpen(){
        settingsOpen = false;
    }

    public MainGame getMainGame(){
        return game;
    }
}
