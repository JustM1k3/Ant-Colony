package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.model.Statistics;

public class GameOverView implements Screen {

    private final GameScreen screen;
    private final String winnerName;
    private final Statistics statsA;
    private final Statistics statsB;

    private Stage stage;
    private Skin skin;

    // Labels als Member für dynamische Schriftgröße
    private Label winnerLabel;
    private Label colonyALabel, roundsALabel, foodALabel, antsALabel;
    private Label colonyBLabel, roundsBLabel, foodBLabel, antsBLabel;
    private TextButton backButton;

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

        setupUI();
    }

    private void setupUI() {
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        stage.addActor(mainTable);

        float fontScale = getFontScale();
        Label.LabelStyle labelStyle = new Label.LabelStyle(skin.getFont("default"), Color.WHITE);

        // Gewinner oben
        winnerLabel = new Label("Gewinner: " + winnerName, labelStyle);
        winnerLabel.setFontScale(2f * fontScale);

        // Kolonien-Statistiken
        Table coloniesTable = new Table();

        Table colonyATable = new Table();
        colonyALabel = new Label("Colony A", labelStyle); colonyALabel.setFontScale(fontScale);
        roundsALabel = new Label("Runden überlebt: " + statsA.getRoundsSurvived(), labelStyle); roundsALabel.setFontScale(fontScale);
        foodALabel = new Label("Gesammeltes Essen: " + statsA.getTotalFoodCollected(), labelStyle); foodALabel.setFontScale(fontScale);
        antsALabel = new Label("Verbleibende Ameisen: " + statsA.getRemainingAnts(), labelStyle); antsALabel.setFontScale(fontScale);

        colonyATable.add(colonyALabel).pad(10 * fontScale).row();
        colonyATable.add(roundsALabel).row();
        colonyATable.add(foodALabel).row();
        colonyATable.add(antsALabel).row();

        Table colonyBTable = new Table();
        colonyBLabel = new Label("Colony B", labelStyle); colonyBLabel.setFontScale(fontScale);
        roundsBLabel = new Label("Runden überlebt: " + statsB.getRoundsSurvived(), labelStyle); roundsBLabel.setFontScale(fontScale);
        foodBLabel = new Label("Gesammeltes Essen: " + statsB.getTotalFoodCollected(), labelStyle); foodBLabel.setFontScale(fontScale);
        antsBLabel = new Label("Verbleibende Ameisen: " + statsB.getRemainingAnts(), labelStyle); antsBLabel.setFontScale(fontScale);

        colonyBTable.add(colonyBLabel).pad(10 * fontScale).row();
        colonyBTable.add(roundsBLabel).row();
        colonyBTable.add(foodBLabel).row();
        colonyBTable.add(antsBLabel).row();

        coloniesTable.add(colonyATable).expandX().left().pad(20 * fontScale);
        coloniesTable.add(colonyBTable).expandX().right().pad(20 * fontScale);

        // Button
        backButton = new TextButton("Zurück zum Hauptmenü", skin);
        backButton.getLabel().setFontScale(1.8f); // Button-Schrift statisch
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                screen.getMainGame().setScreen(new StartView(screen.getMainGame()));
                dispose();
            }
        });

        mainTable.top();
        mainTable.add(winnerLabel).colspan(2).padTop(20 * fontScale).row();
        mainTable.add(coloniesTable).expand().row();
        mainTable.add(backButton).width(250).height(60).padBottom(100).colspan(2).row(); // Abstand 100px vom unteren Rand
    }

    private float getFontScale() {
        // Referenzhöhe 800, leicht vergrößert
        return (stage.getViewport().getScreenHeight() / 800f) * 1.4f;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.125f, 0.125f, 0.145f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);

        // Schriftgrößen dynamisch anpassen
        float fontScale = getFontScale();
        winnerLabel.setFontScale(2f * fontScale);

        colonyALabel.setFontScale(fontScale);
        roundsALabel.setFontScale(fontScale);
        foodALabel.setFontScale(fontScale);
        antsALabel.setFontScale(fontScale);

        colonyBLabel.setFontScale(fontScale);
        roundsBLabel.setFontScale(fontScale);
        foodBLabel.setFontScale(fontScale);
        antsBLabel.setFontScale(fontScale);

        // Button bleibt statisch
        backButton.getLabel().setFontScale(1f);
    }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
