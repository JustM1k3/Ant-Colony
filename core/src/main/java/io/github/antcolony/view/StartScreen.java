package io.github.antcolony.view;

import com.badlogic.gdx.*;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.antcolony.MainGame;
import io.github.antcolony.controller.GameScreen;


public class StartScreen implements Screen {

    private Stage stage;
    private Skin skin;

    public StartScreen(MainGame game) {
        stage = new Stage(new ScreenViewport());

        Gdx.input.setInputProcessor(stage);


        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);
        Texture startTex = new Texture(Gdx.files.internal("ui/Start.png"));
        Texture startTexPressed = new Texture(Gdx.files.internal("ui/bild.png"));
        Texture endTex = new Texture(Gdx.files.internal("ui/Start.png"));
        Texture endTexPressed = new Texture(Gdx.files.internal("ui/bild.png"));

        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.up   = new TextureRegionDrawable(new TextureRegion(startTex));
        style.down = new TextureRegionDrawable(new TextureRegion(startTexPressed));
        style.up   = new TextureRegionDrawable(new TextureRegion(endTex));
        style.down = new TextureRegionDrawable(new TextureRegion(endTexPressed));

        ImageButton startButton = new ImageButton(style);
        ImageButton exitButton = new ImageButton(style);


        startButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                game.startGame();
            }
        });

        exitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        table.add(startButton).pad(10).row();
        table.add(exitButton).pad(10).row();
    }

    @Override
    public void render(float delta) {
        Texture antTexture = new Texture(Gdx.files.internal("ui/Ant.png"));
        SpriteBatch batch = new SpriteBatch();
        Gdx.gl.glClearColor(0.5f, 0.8f, 0.3f, 1); // r,g,b,a
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        batch.begin();
        batch.draw(antTexture, 100, 50);
        batch.end();

        stage.act(delta);
        stage.draw();
    }

    @Override public void dispose() { stage.dispose(); skin.dispose(); }
    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
