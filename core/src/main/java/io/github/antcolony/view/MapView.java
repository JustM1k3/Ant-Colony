package io.github.antcolony.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import io.github.antcolony.controller.GameController;
import io.github.antcolony.controller.MainGame;
import io.github.antcolony.model.Settings;
import io.github.antcolony.model.*;

import java.util.HashMap;
import java.util.Map;

public class MapView{

    OrthographicCamera camera;
    private TiledMap map;
    private TiledMapRenderer renderer;


    private final TiledMapTileLayer backgroundLayer;
    private final TiledMapTileLayer obstacleLayer;
    private TiledMapTileLayer foodLayer;
    private TiledMapTileLayer pheromoneLayer;
    private TiledMapTileLayer antLayer;


    private final Map<String, Texture> textures = new HashMap<>();
    private final Map<String, StaticTiledMapTile> tiles = new HashMap<>();

    private final MainGame game;
    private static final int TILE_SIZE = 32;
    private final int WIDTH_IN_TILES;
    private final int HEIGHT_IN_TILES;

    public MapView(MainGame game){
        super();
        this.game = game;
        WIDTH_IN_TILES = game.getController().getMap().getX_MAP_SIZE();
        HEIGHT_IN_TILES = game.getController().getMap().getY_MAP_SIZE();
        this.backgroundLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        this.obstacleLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        this.foodLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        this.pheromoneLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        this.antLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
    }

    public void create(){
        loadAssets();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, WIDTH_IN_TILES*TILE_SIZE, HEIGHT_IN_TILES*TILE_SIZE);

        map = new TiledMap();

        map.getLayers().add(backgroundLayer);
        map.getLayers().add(foodLayer);
        map.getLayers().add(pheromoneLayer);
        map.getLayers().add(antLayer);
        map.getLayers().add(obstacleLayer);

        drawStaticElements();

        renderer = new OrthogonalTiledMapRenderer(map);
    }

    private void loadAssets() {
        textures.put("background", new Texture(Gdx.files.internal("ui/MapTextures/background.png")));
        textures.put("ant1", new Texture(Gdx.files.internal("ui/MapTextures/ant1.png")));
        textures.put("ant2", new Texture(Gdx.files.internal("ui/MapTextures/ant2.png")));
        textures.put("pheromone1", new Texture(Gdx.files.internal("ui/MapTextures/ant1Pheromone.png")));
        textures.put("pheromone2", new Texture(Gdx.files.internal("ui/MapTextures/ant2Pheromone.png")));
        textures.put("food", new Texture(Gdx.files.internal("ui/MapTextures/food.png")));
        textures.put("obstacle", new Texture(Gdx.files.internal("ui/MapTextures/obstacle.png")));
        textures.put("border", new Texture(Gdx.files.internal("ui/MapTextures/border.png")));
        textures.put("antHill", new Texture(Gdx.files.internal("ui/MapTextures/antHill.png")));

        textures.forEach((key, value) -> tiles.put(key, new StaticTiledMapTile(new TextureRegion(value))));
    }

    private void drawStaticElements() {
        for (int x = 0; x < WIDTH_IN_TILES; x++) {
            for (int y = 0; y < HEIGHT_IN_TILES; y++) {
                // Create background for all cells
                TiledMapTileLayer.Cell backgroundCell = new TiledMapTileLayer.Cell();
                backgroundCell.setTile(tiles.get("background"));
                backgroundLayer.setCell(x, y, backgroundCell);

                // Create "static" elements (obstacles, etc.)
                for (GameElement element : game.getController().getMap().getField(x, y)) {
                    if (element instanceof Obstacle) {
                        setCell(obstacleLayer, x, y, "obstacle");
                    } else if (element instanceof Border) {
                        setCell(obstacleLayer, x, y, "border");
                    } else if (element instanceof AntHill) {
                        setCell(obstacleLayer, x, y, "antHill");
                    }
                }
            }
        }
    }

    private void setCell(TiledMapTileLayer layer, int x, int y, String tileName) {
        TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
        cell.setTile(tiles.get(tileName));
        layer.setCell(x, y, cell);
    }

    public void updateMap() {
        map.getLayers().remove(antLayer);
        map.getLayers().remove(foodLayer);
        map.getLayers().remove(pheromoneLayer);

        antLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        foodLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        pheromoneLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);

        for (int x = 0; x < WIDTH_IN_TILES; x++) {
            for (int y = 0; y < HEIGHT_IN_TILES; y++) {
                for (GameElement element : game.getController().getMap().getField(x, y)) {
                    if (element instanceof Ant) {
                        String tileName = (((Ant) element).getColonyID() == 0) ? "ant1" : "ant2";
                        setCell(antLayer, x, y, tileName);
                    } else if (element instanceof Food) {
                        setCell(foodLayer, x, y, "food");
                    } else if (element instanceof Pheromone) {
                        String tileName = (((Pheromone) element).getColonyID() == 0) ? "pheromone1" : "pheromone2";
                        setCell(pheromoneLayer, x, y, tileName);
                    }
                }
            }
        }

        map.getLayers().add(foodLayer);
        map.getLayers().add(pheromoneLayer);
        pheromoneLayer.setVisible(Settings.getPheromoneVisibility());
        map.getLayers().add(antLayer);
    }
    public void render() {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        renderer.setView(camera);
        renderer.render();
    }

    public void dispose() {
        map.dispose();
        textures.values().forEach(Texture::dispose);
    }
}
