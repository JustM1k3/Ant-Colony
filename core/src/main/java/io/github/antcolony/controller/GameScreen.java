package io.github.antcolony.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import io.github.antcolony.MainGame;
import io.github.antcolony.view.MapView;
import io.github.antcolony.view.SettingsScreen;

public class GameScreen implements Screen {
    private final MainGame game;
    private final GameController controller;
    private final MapView view;

    private float timeSinceLastUpdate = 0;
    private static float UPDATE_INTERVAL = Settings.getGameSpeed();

    public GameScreen(GameController controller, MapView view, MainGame game) {
        this.controller = controller;
        this.view = view;
        this.game = game;
        view.create(); // init Texturen, Karten etc.
    }

    @Override
    public void render(float delta) {
        timeSinceLastUpdate += delta;
        UPDATE_INTERVAL = Settings.getGameSpeed();

        if (!controller.isGameOver() && timeSinceLastUpdate >= UPDATE_INTERVAL) {
            controller.executeNextRound();
            view.updateMap(); // aktualisiert Tiles
            timeSinceLastUpdate = 0;
        }
        view.render();

        // ESC abfangen
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new SettingsScreen(game,this));
        }
    }

    // Rest der Methoden kannst du leer lassen oder an view weitergeben
    public void resize(int width, int height) {}
    public void pause() {}
    public void resume() {}
    public void hide() {}
    public void dispose() {
        view.dispose();
    }
    public void show() {}
}
