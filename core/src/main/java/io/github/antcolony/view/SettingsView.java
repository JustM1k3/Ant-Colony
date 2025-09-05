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
    }

    @Override
    public void show() {
        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);
        setupUI();
    }

    private void setupUI() {
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle labelStyle = new Label.LabelStyle(skin.getFont("default"), Color.BLACK);
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = skin.getFont("default");
        buttonStyle.fontColor = Color.BLACK;
        buttonStyle.overFontColor = Color.DARK_GRAY;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        // Game Speed
        Label speedLabel = new Label("Game Speed:", labelStyle);
        SelectBox<String> speedBox = new SelectBox<String>(skin);
        speedBox.setItems("Slow", "Normal", "Fast");

        Settings.Speed gameSpeed = Settings.getGameSpeedSetting();
        if (gameSpeed == Settings.Speed.SLOW) {
            speedBox.setSelected("Slow");
        } else if (gameSpeed == Settings.Speed.NORMAL) {
            speedBox.setSelected("Normal");
        } else if (gameSpeed == Settings.Speed.FAST) {
            speedBox.setSelected("Fast");
        }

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

        table.add(speedLabel).pad(10);
        table.add(speedBox).pad(10).row();

        // Game Mode
        Label modeLabel = new Label("Game Mode:", labelStyle);
        SelectBox<String> modeBox = new SelectBox<String>(skin);
        modeBox.setItems("Easy", "Normal", "Hard");

        Settings.Difficulty currentDifficulty = Settings.getDifficulty();
        if (currentDifficulty == null) {
            currentDifficulty = Settings.Difficulty.EASY;
            Settings.setDifficulty(currentDifficulty);
        }

        if (currentDifficulty == Settings.Difficulty.EASY) {
            modeBox.setSelected("Easy");
        } else if (currentDifficulty == Settings.Difficulty.MEDIUM) {
            modeBox.setSelected("Normal");
        } else if (currentDifficulty == Settings.Difficulty.HARD) {
            modeBox.setSelected("Hard");
        }

        if (previousScreen instanceof GameScreen) {
            modeBox.setDisabled(true);
        } else {
            modeBox.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    String selected = modeBox.getSelected();
                    if (selected.equals("Easy")) {
                        Settings.setDifficulty(Settings.Difficulty.EASY);
                    } else if (selected.equals("Normal")) {
                        Settings.setDifficulty(Settings.Difficulty.MEDIUM);
                    } else if (selected.equals("Hard")) {
                        Settings.setDifficulty(Settings.Difficulty.HARD);
                    }
                }
            });
        }

        table.add(modeLabel).pad(10);
        table.add(modeBox).pad(10).row();

        // Resolution
        Label resLabel = new Label("Resolution:", labelStyle);
        SelectBox<String> resBox = new SelectBox<String>(skin);
        resBox.setItems("800x600", "1280x720", "1920x1080");
        resBox.setSelected(Gdx.graphics.getWidth() + "x" + Gdx.graphics.getHeight());

        resBox.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                String[] parts = resBox.getSelected().split("x");
                int width = Integer.parseInt(parts[0]);
                int height = Integer.parseInt(parts[1]);
                Gdx.graphics.setWindowedMode(width, height);
                stage.getViewport().update(width, height, true);
            }
        });

        table.add(resLabel).pad(10);
        table.add(resBox).pad(10).row();

        // Pheromone checkbox
        Label pherLabel = new Label("Pheromone anzeigen:", labelStyle);
        CheckBox pherCheck = new CheckBox("", skin);
        pherCheck.setChecked(Settings.getPheromoneVisibility());
        pherCheck.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Settings.togglePheromoneVisibility();
                pherCheck.setChecked(Settings.getPheromoneVisibility());
            }
        });

        table.add(pherLabel).pad(10);
        table.add(pherCheck).pad(10).row();

        // Back button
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

        // Quit button
        if (previousScreen instanceof GameScreen) {
            TextButton quitButton = new TextButton("Quit Game", buttonStyle);
            quitButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    if (previousScreen instanceof GameScreen) {
                        GameScreen gs = (GameScreen) previousScreen;
                        gs.dispose();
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
        Gdx.gl.glClearColor(0.125f, 0.125f, 0.145f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {}
    @Override
    public void pause() {}
    @Override
    public void resume() {}
    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
