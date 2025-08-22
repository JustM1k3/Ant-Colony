package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.MainGame;

public class SettingsScreen implements Screen {

    private Stage stage;
    private Skin skin;
    private MainGame game;
    private Screen previousScreen;

    public SettingsScreen(MainGame game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;

        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label title = new Label("Settings", skin);
        table.add(title).colspan(2).pad(10).row();

        table.add(new Label("Game Speed:", skin));
        SelectBox<String> speedBox = new SelectBox<>(skin);
        speedBox.setItems("Slow", "Normal", "Fast");
        table.add(speedBox).pad(10).row();

        table.add(new Label("Game Mode:", skin));
        SelectBox<String> modeBox = new SelectBox<>(skin);
        modeBox.setItems("Easy", "Normal", "Hard");
        table.add(modeBox).pad(10).row();

        table.add(new Label("Resolution:", skin));
        SelectBox<String> resBox = new SelectBox<>(skin);
        resBox.setItems("800x600", "1280x720", "1920x1080");
        table.add(resBox).pad(10).row();

        CheckBox pheromoneBox = new CheckBox("Pheromone anzeigen", skin);
        table.add(pheromoneBox).colspan(2).pad(10).row();

        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new StartScreen(game)); // NEUER StartScreen
                dispose();
            }
        });
        table.add(backButton).colspan(2).pad(10).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.5f, 0.8f, 0.3f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();

        stage.getBatch().begin();
        stage.getBatch().end();
    }

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }

    @Override
    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
