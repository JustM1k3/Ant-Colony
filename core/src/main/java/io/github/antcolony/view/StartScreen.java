package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.MainGame;
import io.github.antcolony.controller.Settings;

public class StartScreen implements Screen {

    private Stage stage;
    private Skin skin;
    private Texture antTexture;
    private MainGame game;

    public StartScreen(MainGame game) {
        this.game = game;
        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        antTexture = new Texture(Gdx.files.internal("ui/Ant.png"));

        TextButton startButton = new TextButton("Start Game", skin);
        TextButton settingsButton = new TextButton("Settings", skin);
        TextButton exitButton = new TextButton("Exit", skin);

        startButton.addListener(new ClickListener() {
            //TODO hier an startGame die ausgewählte Difficulty übergeben
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startGame(Settings.Difficulty.EASY);
            }
        });

        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsScreen(game, StartScreen.this));
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        table.add(startButton).width(200).height(60).pad(10).row();
        table.add(settingsButton).width(200).height(60).pad(10).row();
        table.add(exitButton).width(200).height(60).pad(10).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.5f, 0.8f, 0.3f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();

        stage.getBatch().begin();
        stage.getBatch().draw(antTexture, 100, 50);
        stage.getBatch().end();
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        antTexture.dispose();
    }

    @Override
    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
