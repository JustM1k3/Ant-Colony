package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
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
import io.github.antcolony.model.Statistics;

public class GameOverView implements Screen {

    private final GameScreen screen;
    private final String winnerName;
    private final Statistics statsA;
    private final Statistics statsB;

    private Stage stage;
    private Skin skin;
    private SpriteBatch batch;
    private BitmapFont font;

    public GameOverView(GameScreen screen, String winnerName,
                        Statistics statsA, Statistics statsB) {
        this.screen = screen;
        this.winnerName = winnerName;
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

        // Gewinner oben
        Label winnerLabel = new Label("Gewinner: " + winnerName, labelStyle);
        winnerLabel.setFontScale(2);
        table.add(winnerLabel).colspan(2).pad(20).row();

        // Tabelle für Kolonien nebeneinander
        Table coloniesTable = new Table();

        // Colony A links
        Table colonyATable = new Table();
        colonyATable.add(new Label("Colony A", labelStyle)).pad(10).row();
        colonyATable.add(new Label("Runden überlebt: " + statsA.getRoundsSurvived(), labelStyle)).row();
        colonyATable.add(new Label("Gesammeltes Essen: " + statsA.getTotalFoodCollected(), labelStyle)).row();
        colonyATable.add(new Label("Verbleibende Ameisen: " + statsA.getRemainingAnts(), labelStyle)).row();

        // Colony B rechts
        Table colonyBTable = new Table();
        colonyBTable.add(new Label("Colony B", labelStyle)).pad(10).row();
        colonyBTable.add(new Label("Runden überlebt: " + statsB.getRoundsSurvived(), labelStyle)).row();
        colonyBTable.add(new Label("Gesammeltes Essen: " + statsB.getTotalFoodCollected(), labelStyle)).row();
        colonyBTable.add(new Label("Verbleibende Ameisen: " + statsB.getRemainingAnts(), labelStyle)).row();

        coloniesTable.add(colonyATable).expandX().left().pad(20);
        coloniesTable.add(colonyBTable).expandX().right().pad(20);
        table.add(coloniesTable).expand().row();

        // Button zurück zum Hauptmenü
        TextButton backButton = new TextButton("Zurück zum Hauptmenü", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                screen.getMainGame().setScreen(new StartView(screen.getMainGame()));
                dispose();
            }
        });

        table.add(backButton).width(250).height(60).pad(20).colspan(2).row();
    }

    @Override
    public void render(float delta) {
        // Hintergrundfarbe #202025
        Gdx.gl.glClearColor(0.125f, 0.125f, 0.145f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
        batch.dispose();
        font.dispose();
    }
}
