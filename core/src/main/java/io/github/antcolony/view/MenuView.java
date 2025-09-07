package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class MenuView implements Screen {

    private Stage stage;
    private Skin skin;
    private final MainGame game;

    public MenuView(MainGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        // Create stage and skin for UI
        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);

        setupUI();
    }

    private void setupUI() {
        // Root table for layout
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // Main menu buttons
        TextButton startButton = new TextButton("Start Game", skin);
        TextButton settingsButton = new TextButton("Settings", skin);
        TextButton exitButton = new TextButton("Exit", skin);

        // Start game button → begin a new session
        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startGame();
                dispose();
            }
        });

        // Settings button → open settings screen
        settingsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new SettingsView(game, MenuView.this));
            }
        });

        // Exit button → close application
        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        // Add buttons to table layout
        table.add(startButton).width(200).height(60).pad(10).row();
        table.add(settingsButton).width(200).height(60).pad(10).row();
        table.add(exitButton).width(200).height(60).pad(10).row();
    }

    @Override
    public void render(float delta) {
        // Clear screen
        Gdx.gl.glClearColor(0.125f, 0.125f, 0.145f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Update and draw stage
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {
        if(stage != null) stage.dispose();
        if(skin != null) skin.dispose();
    }

    @Override
    public void resize(int width, int height) {
        if(stage != null) stage.getViewport().update(width, height, true);
    }

    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
