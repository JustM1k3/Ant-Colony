package io.github.antcolony.controller;

import com.badlogic.gdx.Screen;
import io.github.antcolony.view.MapView;

public class GameScreen implements Screen {

    private final GameController controller;
    private final MapView view;

    private float timeSinceLastUpdate = 0;
    private static float UPDATE_INTERVAL = Settings.getGameSpeed();

    public GameScreen(GameController controller, MapView view) {
        this.controller = controller;
        this.view = view;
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

        view.render(); // reine Darstellung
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
