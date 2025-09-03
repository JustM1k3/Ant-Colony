package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.MainGame;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.controller.Statistics;

public class GameOverScreen implements Screen {

    private final MainGame game;
    private final Stage stage;
    private final Skin skin;
    private final String winnerName;
    private final GameController controller;
    private final Statistics statsA;
    private final Statistics statsB;

    public GameOverScreen(MainGame game, String winnerName, GameController controller,
                          Statistics statsA, Statistics statsB) {
        this.game = game;
        this.winnerName = winnerName;
        this.controller = controller;
        this.statsA = statsA;
        this.statsB = statsB;

        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);

        // Layout-Tabelle
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        // Label-Style
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.WHITE;

        // Gewinner
        Label winnerLabel = new Label("Gewinner: " + winnerName, labelStyle);
        winnerLabel.setFontScale(2);
        table.add(winnerLabel).pad(20).row();

        // --- Statistik Colony A ---
        table.add(new Label("Colony A", labelStyle)).pad(10).row();
        table.add(new Label("Runden überlebt: " + statsA.getRoundsSurvived(), labelStyle)).row();
        table.add(new Label("Gesammeltes Essen: " + statsA.getTotalFoodCollected(), labelStyle)).row();
        table.add(new Label("Verbleibende Ameisen: " + statsA.getRemainingAnts(), labelStyle)).row();

        // --- Statistik Colony B ---
        table.add(new Label("Colony B", labelStyle)).pad(10).row();
        table.add(new Label("Runden überlebt: " + statsB.getRoundsSurvived(), labelStyle)).row();
        table.add(new Label("Gesammeltes Essen: " + statsB.getTotalFoodCollected(), labelStyle)).row();
        table.add(new Label("Verbleibende Ameisen: " + statsB.getRemainingAnts(), labelStyle)).row();

        // --- Buttons ---
        TextButton restartButton = new TextButton("Neustart", skin);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                //game.startGame(); // evtl. mit Schwierigkeitsgrad / Speed erweitern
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
