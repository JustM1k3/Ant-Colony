package io.github.antcolony.view;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.maps.tiled.tiles.StaticTiledMapTile;
import com.badlogic.gdx.utils.Null;
import io.github.antcolony.controller.Settings;
import io.github.antcolony.model.*;

import java.util.Random;

public class MapView{

    OrthographicCamera camera;
    private TiledMap map;
    private TiledMapRenderer renderer;

    private final Texture backgroundTexture = new Texture(Gdx.files.internal("ui/MapTextures/background.png"));
    private final Texture ant1Texture = new Texture(Gdx.files.internal("ui/MapTextures/ant1.png"));
    private final Texture ant2Texture = new Texture(Gdx.files.internal("ui/MapTextures/ant2.png"));
    private final Texture pheromone1Texture = new Texture(Gdx.files.internal("ui/MapTextures/ant1Pheromone.png"));
    private final Texture pheromone2Texture = new Texture(Gdx.files.internal("ui/MapTextures/ant2Pheromone.png"));
    private final Texture foodTexture = new Texture(Gdx.files.internal("ui/MapTextures/food.png"));
    private final Texture obstacleTexture = new Texture(Gdx.files.internal("ui/MapTextures/obstacle.png"));
    private final Texture borderTexture = new Texture(Gdx.files.internal("ui/MapTextures/border.png"));
    private final Texture antHillTexture = new Texture(Gdx.files.internal("ui/MapTextures/antHill.png"));

    private final Map gameMap;
    TiledMapTileLayer backgroundLayer;
    TiledMapTileLayer foodLayer;
    TiledMapTileLayer pheromoneLayer;
    TiledMapTileLayer antLayer;
    TiledMapTileLayer obstacleLayer;
    TextureRegion backgroundRegion = new TextureRegion(backgroundTexture);
    StaticTiledMapTile backgroundTile = new StaticTiledMapTile(backgroundRegion);
    TextureRegion ant1Region = new TextureRegion(ant1Texture);
    StaticTiledMapTile ant1Tile = new StaticTiledMapTile(ant1Region);
    TextureRegion pheromone1Region = new TextureRegion(pheromone1Texture);
    StaticTiledMapTile pheromone1Tile = new StaticTiledMapTile(pheromone1Region);
    TextureRegion ant2Region = new TextureRegion(ant2Texture);
    StaticTiledMapTile ant2Tile = new StaticTiledMapTile(ant2Region);
    TextureRegion pheromone2Region = new TextureRegion(pheromone2Texture);
    StaticTiledMapTile pheromone2Tile = new StaticTiledMapTile(pheromone2Region);
    TextureRegion foodRegion = new TextureRegion(foodTexture);
    StaticTiledMapTile foodTile = new StaticTiledMapTile(foodRegion);

    TextureRegion obstacleRegion = new TextureRegion(obstacleTexture);
    StaticTiledMapTile obstacleTile = new StaticTiledMapTile(obstacleRegion);
    TextureRegion borderRegion = new TextureRegion(borderTexture);
    StaticTiledMapTile borderTile = new StaticTiledMapTile(borderRegion);
    TextureRegion antHillRegion = new TextureRegion(antHillTexture);
    StaticTiledMapTile antHillTile = new StaticTiledMapTile(antHillRegion);

    private static final int TILE_SIZE = 32;
    private final int WIDTH_IN_TILES;
    private final int HEIGHT_IN_TILES;

    public MapView(Map gameMap){
        super();
        this.gameMap = gameMap;
        WIDTH_IN_TILES = gameMap.getX_MAP_SIZE();
        HEIGHT_IN_TILES = gameMap.getY_MAP_SIZE();
    }

    public void create(){

        camera = new OrthographicCamera();
        camera.setToOrtho(false, WIDTH_IN_TILES*TILE_SIZE, HEIGHT_IN_TILES*TILE_SIZE);


        int widthInTiles = gameMap.getX_MAP_SIZE();
        int heightInTiles = gameMap.getY_MAP_SIZE();

        map = new TiledMap();
        backgroundLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);
        foodLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);
        pheromoneLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);
        antLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);
        obstacleLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);

        for(int x = 0; x < widthInTiles; x++) {
            for (int y = 0; y < heightInTiles; y++) {
                TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
                cell.setTile(backgroundTile);
                backgroundLayer.setCell(x, y, cell);

                for(GameElement element: gameMap.getField(x,y)){
                    if(element instanceof Ant){
                        TiledMapTileLayer.Cell antCell = new TiledMapTileLayer.Cell();
                        if(((Ant) element).getColonyID() == 0){
                            antCell.setTile(ant1Tile);
                        }else{
                            antCell.setTile(ant2Tile);
                        }
                        antLayer.setCell(x, y, antCell);
                    }else if(element instanceof Food){
                        TiledMapTileLayer.Cell foodCell = new TiledMapTileLayer.Cell();
                        foodCell.setTile(foodTile);
                        foodLayer.setCell(x, y, foodCell);
                    }else if(element instanceof Obstacle){
                        TiledMapTileLayer.Cell obstacleCell = new TiledMapTileLayer.Cell();
                        obstacleCell.setTile(obstacleTile);
                        obstacleLayer.setCell(x, y, obstacleCell);
                    }else if(element instanceof Border){
                        TiledMapTileLayer.Cell borderCell = new TiledMapTileLayer.Cell();
                        borderCell.setTile(borderTile);
                        obstacleLayer.setCell(x, y, borderCell);
                    }else if(element instanceof AntHill){
                        TiledMapTileLayer.Cell antHillCell = new TiledMapTileLayer.Cell();
                        antHillCell.setTile(antHillTile);
                        obstacleLayer.setCell(x, y, antHillCell);
                    }else if(element instanceof Pheromone){
                        Pheromone pheromone = (Pheromone) element;
                        TiledMapTileLayer.Cell pheromoneCell = new TiledMapTileLayer.Cell();

                        if(pheromone.getColonyID() == 0){
                            pheromoneCell.setTile(pheromone1Tile);
                        }else{
                            pheromoneCell.setTile(pheromone2Tile);
                        }
                        pheromoneLayer.setCell(x, y, pheromoneCell);
                    }
                }
            }
        }

        map.getLayers().add(backgroundLayer);
        map.getLayers().add(foodLayer);
        map.getLayers().add(pheromoneLayer);
        map.getLayers().add(antLayer);
        map.getLayers().add(obstacleLayer);
        renderer = new OrthogonalTiledMapRenderer(map);
    }

    public void updateMap() {
        // Entferne den alten Ameisenlayer (immer Layer 2)
        map.getLayers().remove(antLayer);
        map.getLayers().remove(foodLayer);
        map.getLayers().remove(pheromoneLayer);

        antLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        foodLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        pheromoneLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);

        for (int x = 0; x < WIDTH_IN_TILES; x++) {
            for (int y = 0; y < HEIGHT_IN_TILES; y++) {
                for (GameElement element : gameMap.getField(x, y)) {
                    if (element instanceof Ant) {
                        TiledMapTileLayer.Cell antCell = new TiledMapTileLayer.Cell();
                        if(((Ant) element).getColonyID() == 0){
                            antCell.setTile(ant1Tile);
                        }else{
                            antCell.setTile(ant2Tile);
                        }
                        antLayer.setCell(x, y, antCell);
                    }else if(element instanceof Food){
                        TiledMapTileLayer.Cell foodCell = new TiledMapTileLayer.Cell();
                        foodCell.setTile(foodTile);
                        foodLayer.setCell(x, y, foodCell);
                    }else if(element instanceof Pheromone){
                        Pheromone pheromone = (Pheromone) element;
                        TiledMapTileLayer.Cell pheromoneCell = new TiledMapTileLayer.Cell();

                        if(pheromone.getColonyID() == 0){
                            pheromoneCell.setTile(pheromone1Tile);
                        }else{
                            pheromoneCell.setTile(pheromone2Tile);
                        }
                        pheromoneLayer.setCell(x, y, pheromoneCell);
                    }
                }
            }
        }

        map.getLayers().add(foodLayer);
        if(Settings.getPheromoneVisibility()){
            map.getLayers().add(pheromoneLayer);
        }
        map.getLayers().add(antLayer);
    }
    public void render() {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        renderer.setView(camera);
        renderer.render();
    }

    public void dispose() {
        backgroundTexture.dispose();
        map.dispose();
    }
}
