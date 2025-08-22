package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.MainGame;

public class StartScreen implements Screen {

    private Stage stage;
    private SpriteBatch batch;
    private Skin skin;
    private Texture antTexture; // <-- Feld für die Ameise

    public StartScreen(MainGame game) {
        stage = new Stage(new ScreenViewport());
        batch = new SpriteBatch();
        skin = new Skin(Gdx.files.internal("ui/uiskin.json")); // LibGDX Skin Datei

        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        antTexture = new Texture(Gdx.files.internal("ui/Ant.png")); // Ameise laden

        // Buttons erstellen
        TextButton startButton = new TextButton("Start Game", skin);
        TextButton exitButton = new TextButton("Exit", skin);

        // Button Listener
        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startGame();
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // Buttons zur Table hinzufügen
        table.add(startButton).width(200).height(60).pad(10).row();
        table.add(exitButton).width(200).height(60).pad(10).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.5f, 0.8f, 0.3f, 1); // Hintergrundfarbe
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Ameise zeichnen
        batch.begin();
        batch.draw(antTexture, 100, 50); // Position anpassen, falls nötig
        batch.end();

        // Buttons und Stage zeichnen
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        stage.dispose();
        batch.dispose();
        skin.dispose();
        antTexture.dispose(); // Ameise freigeben
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
