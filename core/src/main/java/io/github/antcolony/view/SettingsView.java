package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.controller.MainGame;
import io.github.antcolony.model.Settings;

public class SettingsView implements Screen {

    private Stage stage;
    private Skin skin;
    private final MainGame game;
    private final Screen previousScreen;

    public SettingsView(MainGame game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;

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

        switch (Settings.getGameSpeedSetting()) {
            case SLOW:
                speedBox.setSelected("Slow");
                break;
            case NORMAL:
                speedBox.setSelected("Normal");
                break;
            case FAST:
                speedBox.setSelected("Fast");
                break;
        }

        table.add(speedLabel).pad(10);
        table.add(speedBox).pad(10).row();

        speedBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String selected = speedBox.getSelected();
                if (selected.equals("Slow")) {
                    Settings.setGameSpeed(Settings.Speed.SLOW);
                } else if (selected.equals("Normal")) {
                    Settings.setGameSpeed(Settings.Speed.NORMAL);
                } else if (selected.equals("Fast")) {
                    Settings.setGameSpeed(Settings.Speed.FAST);
                }
            }
        });


        Label modeLabel = new Label("Game Mode:", labelStyle);
        SelectBox<String> modeBox = new SelectBox<>(skin);
        modeBox.setItems("Easy", "Normal", "Hard");

        Settings.Difficulty currentDifficulty = Settings.getDifficulty();
        if (currentDifficulty == null) {
            currentDifficulty = Settings.Difficulty.EASY;
            Settings.setDifficulty(currentDifficulty);
        }

        switch (currentDifficulty) {
            case EASY: modeBox.setSelected("Easy"); break;
            case MEDIUM: modeBox.setSelected("Normal"); break;
            case HARD: modeBox.setSelected("Hard"); break;
        }
        if (previousScreen instanceof GameScreen) {
            modeBox.setDisabled(true);
        } else {
            modeBox.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    String selected = modeBox.getSelected();
                    if ("Easy".equals(selected)) Settings.setDifficulty(Settings.Difficulty.EASY);
                    else if ("Normal".equals(selected)) Settings.setDifficulty(Settings.Difficulty.MEDIUM);
                    else if ("Hard".equals(selected)) Settings.setDifficulty(Settings.Difficulty.HARD);
                }
            });
        }

        table.add(modeLabel).pad(10);
        table.add(modeBox).pad(10).row();


        Label resLabel = new Label("Resolution:", labelStyle);
        SelectBox<String> resBox = new SelectBox<>(skin);
        resBox.setItems("800x600", "1280x720", "1920x1080");
        int currentWidth = Gdx.graphics.getWidth();
        int currentHeight = Gdx.graphics.getHeight();
        resBox.setSelected(currentWidth + "x" + currentHeight);

        table.add(resLabel).pad(10);
        table.add(resBox).pad(10).row();

        resBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String selected = resBox.getSelected();
                String[] parts = selected.split("x");
                int width = Integer.parseInt(parts[0]);
                int height = Integer.parseInt(parts[1]);
                Gdx.graphics.setWindowedMode(width, height);

                stage.getViewport().update(width, height, true);
            }
        });

        Label pherLabel = new Label("Pheromone anzeigen:", labelStyle);
        CheckBox pherCheck = new CheckBox("", skin);
        table.add(pherLabel).pad(10);
        table.add(pherCheck).pad(10).row();
        pherCheck.setChecked(Settings.getPheromoneVisibility());
        pherCheck.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Settings.togglePheromoneVisibility();
                pherCheck.setChecked(Settings.getPheromoneVisibility());
            }
        });

        TextButton backButton = new TextButton("Back", buttonStyle);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (previousScreen instanceof GameScreen) {
                    GameScreen gs = (GameScreen) previousScreen;
                    gs.setInputEnabled(true);
                }
                game.setScreen(previousScreen);
                GameScreen.resetSettingsOpen();
                dispose();
            }
        });
        table.add(backButton).colspan(2).width(150).height(60).pad(10).row();

        if (previousScreen instanceof GameScreen) {
            TextButton quitButton = new TextButton("Quit Game", buttonStyle);
            quitButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {

                    if (previousScreen instanceof GameScreen) {
                        ((GameScreen) previousScreen).dispose();
                        GameScreen.resetSettingsOpen();
                    }

                    game.setScreen(new StartView(game));
                    dispose();
                }
            });
            table.add(quitButton).colspan(2).width(150).height(60).pad(10).row();
        }

    }

    @Override
    public void render(float delta) {
        // Hintergrundfarbe #202025
        Gdx.gl.glClearColor(0.125f, 0.125f, 0.145f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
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
