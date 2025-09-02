package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.antcolony.MainGame;
import io.github.antcolony.controller.Statistics;

public class StatisticsScreen implements Screen {

    private final MainGame game;
    private final Statistics statsA;
    private final Statistics statsB;

    private SpriteBatch batch;
    private BitmapFont font;

    public StatisticsScreen(MainGame game, Statistics statsA, Statistics statsB) {
        this.game = game;
        this.statsA = statsA;
        this.statsB = statsB;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        font = new BitmapFont(); // Standardfont, kann später angepasst werden
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        font.draw(batch, "Spielerstatistiken", 300, 450);

        font.draw(batch, "Colony A", 100, 400);
        font.draw(batch, "Runden überlebt: " + statsA.getRoundsSurvived(), 100, 370);
        font.draw(batch, "Gesammeltes Essen: " + statsA.getTotalFoodCollected(), 100, 340);
        font.draw(batch, "Verbleibende Ameisen: " + statsA.getRemainingAnts(), 100, 310);

        font.draw(batch, "Colony B", 400, 400);
        font.draw(batch, "Runden überlebt: " + statsB.getRoundsSurvived(), 400, 370);
        font.draw(batch, "Gesammeltes Essen: " + statsB.getTotalFoodCollected(), 400, 340);
        font.draw(batch, "Verbleibende Ameisen: " + statsB.getRemainingAnts(), 400, 310);

        font.draw(batch, "Drücke ESC zum Zurückkehren", 250, 100);

        batch.end();


        if (Gdx.input.isKeyJustPressed(com.badlogic.gdx.Input.Keys.ESCAPE)) {
            game.setScreen(new StartScreen(game));
        }
    }

    @Override
    public void resize(int width, int height) { }
    @Override
    public void pause() { }
    @Override
    public void resume() { }
    @Override
    public void hide() { }
    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
