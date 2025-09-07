package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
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
        // Initialize stage and UI skin
        stage = new Stage(new ScreenViewport());
        skin = new Skin(Gdx.files.internal("ui/uiskin.json"));
        Gdx.input.setInputProcessor(stage);
        setupUI();
    }

    private void setupUI() {
        // Root layout
        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        Label.LabelStyle labelStyle = new Label.LabelStyle(skin.getFont("default"), Color.BLACK);
        TextButton.TextButtonStyle buttonStyle = new TextButton.TextButtonStyle();
        buttonStyle.font = skin.getFont("default");
        buttonStyle.fontColor = Color.WHITE;
        buttonStyle.overFontColor = Color.BLACK;
        buttonStyle.downFontColor = Color.DARK_GRAY;

        // Game Speed selection
        Label speedLabel = new Label("Game Speed:", skin, "white");
        SelectBox<String> speedBox = new SelectBox<>(skin);
        speedBox.setItems("Slow", "Normal", "Fast");

        // Initialize selection from current setting
        Settings.Speed gameSpeed = Settings.getGameSpeedSetting();
        if (gameSpeed == Settings.Speed.SLOW) {
            speedBox.setSelected("Slow");
        } else if (gameSpeed == Settings.Speed.NORMAL) {
            speedBox.setSelected("Normal");
        } else if (gameSpeed == Settings.Speed.FAST) {
            speedBox.setSelected("Fast");
        }

        // Update setting when user changes value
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

        // Difficulty selection
        Label modeLabel = new Label("Game Mode:", skin, "white");
        SelectBox<String> modeBox = new SelectBox<>(skin);
        modeBox.setItems("Easy", "Normal", "Hard");

        // Initialize selection from current setting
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

        // Disable difficulty change during an active game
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

        // Resolution selection
        Label resLabel = new Label("Resolution:", skin, "white");
        SelectBox<String> resBox = new SelectBox<>(skin);
        resBox.setItems("800x600", "1280x720", "1920x1080");
        resBox.setSelected(Gdx.graphics.getWidth() + "x" + Gdx.graphics.getHeight());

        // Apply resolution change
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

        // Pheromone visibility toggle
        Label pherLabel = new Label("Show Pheromones:", skin, "white");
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
        TextButton backButton = new TextButton("Back", skin);
        backButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (previousScreen instanceof GameScreen) {
                    ((GameScreen) previousScreen).setInputEnabled(true);
                }
                game.setScreen(previousScreen);
                GameScreen.resetSettingsOpen();
                dispose();
            }
        });

        table.add(backButton).colspan(2).width(150).height(60).pad(10).row();

        // Quit button (only visible if opened from GameScreen)
        if (previousScreen instanceof GameScreen) {
            TextButton quitButton = new TextButton("Quit Game", skin);
            quitButton.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    ((GameScreen) previousScreen).dispose();
                    GameScreen.resetSettingsOpen();
                    game.setScreen(new MenuView(game));
                    dispose();
                }
            });
            table.add(quitButton).colspan(2).width(150).height(60).pad(10).row();
        }
    }

    @Override
    public void render(float delta) {
        // Clear screen and render stage
        Gdx.gl.glClearColor(0.125f, 0.125f, 0.145f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        stage.dispose();
        skin.dispose();
    }
}
