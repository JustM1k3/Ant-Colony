package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.sun.tools.javac.comp.Todo;
import io.github.antcolony.MainGame;
import io.github.antcolony.controller.Settings;

public class SettingsScreen implements Screen {

    private Stage stage;
    private Skin skin;

    public SettingsScreen(MainGame game, StartScreen startScreen) {
        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);


        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.BLACK;


        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = skin.getFont("default");
        buttonStyle.fontColor = Color.BLACK;
        buttonStyle.overFontColor = Color.DARK_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;


        Label speedLabel = new Label("Game Speed:", labelStyle);
        SelectBox<String> speedBox = new SelectBox<>(skin);
        speedBox.setItems("Slow", "Normal", "Fast");
        table.add(speedLabel).pad(10);
        table.add(speedBox).pad(10).row();

        //TODO Die GameSpeed kann jetzt über Settings.setGameSpeed(...) angepasst werden.

        Label modeLabel = new Label("Game Mode:", labelStyle);
        SelectBox<String> modeBox = new SelectBox<>(skin);
        modeBox.setItems("Easy", "Normal", "Hard");
        table.add(modeLabel).pad(10);
        table.add(modeBox).pad(10).row();


        Label resLabel = new Label("Resolution:", labelStyle);
        SelectBox<String> resBox = new SelectBox<>(skin);
        resBox.setItems("800x600", "1280x720", "1920x1080");
        table.add(resLabel).pad(10);
        table.add(resBox).pad(10).row();


        Label pherLabel = new Label("Pheromone anzeigen:", labelStyle);
        CheckBox pherCheck = new CheckBox("", skin);
        table.add(pherLabel).pad(10);
        table.add(pherCheck).pad(10).row();


        TextButton backButton = new TextButton("Back", buttonStyle);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new StartScreen(game));
                dispose();
            }
        });
        table.add(backButton).colspan(2).width(100).height(60).pad(10).row();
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
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
