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

    // Labels as members so font size can be adjusted dynamically
    private Label winnerLabel;
    private Label colonyALabel, roundsALabel, foodALabel, antsALabel, totalAntsALabel, totalAntsHatchedALabel ;
    private Label colonyBLabel, roundsBLabel, foodBLabel, antsBLabel, totalAntsBLabel,totalAntsHatchedBLabel;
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

        // Winner label (top, centered)
        winnerLabel = new Label("Winner: " + winnerName, labelStyle);
        winnerLabel.setFontScale(2f * fontScale);

        // Colony statistics
        Table coloniesTable = new Table();

        // Colony A stats
        Table colonyATable = new Table();
        colonyALabel = new Label("Colony A", labelStyle); colonyALabel.setFontScale(fontScale);
        roundsALabel = new Label("Rounds survived: " + statsA.getRoundsSurvived(), labelStyle); roundsALabel.setFontScale(fontScale);
        foodALabel = new Label("Food collected: " + statsA.getTotalFoodCollected(), labelStyle); foodALabel.setFontScale(fontScale);
        antsALabel = new Label("Ants remaining: " + statsA.getRemainingAnts(), labelStyle); antsALabel.setFontScale(fontScale);
        totalAntsALabel = new Label("Ant population: " + statsA.getTotalAntAmount(), labelStyle); totalAntsALabel.setFontScale(fontScale);
        totalAntsHatchedALabel = new Label("Ants born: " + statsA.getTotalAntsHatched(), labelStyle); totalAntsALabel.setFontScale(fontScale);


        colonyATable.add(colonyALabel).pad(10 * fontScale).row();
        colonyATable.add(roundsALabel).row();
        colonyATable.add(foodALabel).row();
        colonyATable.add(antsALabel).row();
        colonyATable.add(totalAntsALabel).row();
        colonyATable.add(totalAntsHatchedALabel).row();

        // Colony B stats
        Table colonyBTable = new Table();
        colonyBLabel = new Label("Colony B", labelStyle); colonyBLabel.setFontScale(fontScale);
        roundsBLabel = new Label("Rounds survived: " + statsB.getRoundsSurvived(), labelStyle); roundsBLabel.setFontScale(fontScale);
        foodBLabel = new Label("Food collected: " + statsB.getTotalFoodCollected(), labelStyle); foodBLabel.setFontScale(fontScale);
        antsBLabel = new Label("Ants remaining: " + statsB.getRemainingAnts(), labelStyle); antsBLabel.setFontScale(fontScale);
        totalAntsBLabel = new Label("Ant population: " + statsB.getTotalAntAmount(), labelStyle); totalAntsBLabel.setFontScale(fontScale);
        totalAntsHatchedBLabel = new Label("Ants born: " + statsB.getTotalAntsHatched(), labelStyle); totalAntsBLabel.setFontScale(fontScale);

        colonyBTable.add(colonyBLabel).pad(10 * fontScale).row();
        colonyBTable.add(roundsBLabel).row();
        colonyBTable.add(foodBLabel).row();
        colonyBTable.add(antsBLabel).row();
        colonyBTable.add(totalAntsBLabel).row();
        colonyBTable.add(totalAntsHatchedBLabel).row();

        coloniesTable.add(colonyATable).expandX().left().pad(20 * fontScale);
        coloniesTable.add(colonyBTable).expandX().right().pad(20 * fontScale);

        // Back to menu button
        backButton = new TextButton("Back to Main Menu", skin);
        backButton.getLabel().setFontScale(1.8f); // Button text size stays fixed
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                screen.getMainGame().setScreen(new MenuView(screen.getMainGame()));
                dispose();
            }
        });

        // Layout structure
        mainTable.top();
        mainTable.add(winnerLabel).colspan(2).padTop(20 * fontScale).row();
        mainTable.add(coloniesTable).expand().row();
        mainTable.add(backButton).width(250).height(60).padBottom(100).colspan(2).row(); // 100px margin from bottom
    }

    private float getFontScale() {
        // Scale font size relative to a reference height of 800px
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
        if (width == 0) width = 1;   // Never 0-Width
        if (height == 0) height = 1; // Never 0-Height

        stage.getViewport().update(width, height, true);

        // Update font sizes when window is resized
        float fontScale = Math.max(0.1f, getFontScale()); // Mindestgröße 0.1f

        winnerLabel.setFontScale(2f * fontScale);

        colonyALabel.setFontScale(fontScale);
        roundsALabel.setFontScale(fontScale);
        foodALabel.setFontScale(fontScale);
        antsALabel.setFontScale(fontScale);
        totalAntsALabel.setFontScale(fontScale);
        totalAntsHatchedALabel.setFontScale(fontScale);

        colonyBLabel.setFontScale(fontScale);
        roundsBLabel.setFontScale(fontScale);
        foodBLabel.setFontScale(fontScale);
        antsBLabel.setFontScale(fontScale);
        totalAntsBLabel.setFontScale(fontScale);
        totalAntsHatchedBLabel.setFontScale(fontScale);

        // Button font size remains fixed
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
