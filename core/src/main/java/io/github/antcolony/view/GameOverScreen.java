package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.MainGame;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.controller.GameScreen;
import io.github.antcolony.controller.Settings;

public class GameOverScreen implements Screen {

    private final MainGame game;
    private final Stage stage;
    private final Skin skin;
    private final String winnerName;
    private final GameController controller;

    public GameOverScreen(MainGame game, String winnerName, GameController controller) {
        this.game = game;
        this.winnerName = winnerName;
        this.controller = controller;

        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.WHITE;

        Label winnerLabel = new Label("Gewinner: " + winnerName, labelStyle);
        winnerLabel.setFontScale(2);
        table.add(winnerLabel).pad(20).row();

        TextButton restartButton = new TextButton("Neustart", skin);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
               //TODO: game.startGame(Settings.getDifficulty(), Settings.getGameSpeed());
                dispose();
            }
        });
        table.add(restartButton).width(200).height(60).pad(10).row();

        TextButton quitButton = new TextButton("Beenden", skin);
        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new StartScreen(game));
                dispose();
            }
        });
        table.add(quitButton).width(200).height(60).pad(10).row();
    }


    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void render(float delta) {
        if(controller.isGameOver()){
            //TODO:String winnerName = getWinner;
            //game.setScreen(new GameOverScreen(game, winnerName))
            return;
        }
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
