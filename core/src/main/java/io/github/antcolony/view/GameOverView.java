package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.controller.MainGame;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.controller.Statistics;

public class GameOverView implements Screen {

    private final MainGame game;
    private final String winnerName;
    private final GameController controller;
    private final Statistics statsA;
    private final Statistics statsB;

    private Stage stage;
    private Skin skin;

    private SpriteBatch batch;
    private BitmapFont font;

    private boolean showStatistics = false;

    public GameOverView(MainGame game, String winnerName, GameController controller,
                                  Statistics statsA, Statistics statsB) {
        this.game = game;
        this.winnerName = winnerName;
        this.controller = controller;
        this.statsA = statsA;
        this.statsB = statsB;
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);

        batch = new SpriteBatch();
        font = new BitmapFont();

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = skin.getFont("default");
        labelStyle.fontColor = Color.WHITE;

        Label winnerLabel = new Label("Gewinner: " + winnerName, labelStyle);
        winnerLabel.setFontScale(2);
        table.add(winnerLabel).pad(20).row();

        table.add(new Label("Colony A", labelStyle)).pad(10).row();
        table.add(new Label("Runden überlebt: " + statsA.getRoundsSurvived(), labelStyle)).row();
        table.add(new Label("Gesammeltes Essen: " + statsA.getTotalFoodCollected(), labelStyle)).row();
        table.add(new Label("Verbleibende Ameisen: " + statsA.getRemainingAnts(), labelStyle)).row();

        table.add(new Label("Colony B", labelStyle)).pad(10).row();
        table.add(new Label("Runden überlebt: " + statsB.getRoundsSurvived(), labelStyle)).row();
        table.add(new Label("Gesammeltes Essen: " + statsB.getTotalFoodCollected(), labelStyle)).row();
        table.add(new Label("Verbleibende Ameisen: " + statsB.getRemainingAnts(), labelStyle)).row();

        TextButton restartButton = new TextButton("Neustart", skin);
        restartButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // TODO: Spiel starten, z.B. game.startGame();
                dispose();
            }
        });
        table.add(restartButton).width(200).height(60).pad(10).row();

        TextButton quitButton = new TextButton("Beenden", skin);
        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.setScreen(new StartView(game));
                dispose();
            }
        });
        table.add(quitButton).width(200).height(60).pad(10).row();

        TextButton statsButton = new TextButton("Statistiken ansehen", skin);
        statsButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                showStatistics = true;
            }
        });
        table.add(statsButton).width(250).height(50).pad(10).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.2f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (showStatistics) {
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

            if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                showStatistics = false;
            }
        } else {
            stage.act(delta);
            stage.draw();
        }
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() { }
    @Override public void resume() { }
    @Override public void hide() { }
    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        batch.dispose();
        font.dispose();
    }
}
