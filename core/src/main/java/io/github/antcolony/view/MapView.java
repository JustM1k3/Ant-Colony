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
import io.github.antcolony.model.*;

import java.util.Random;

public class MapView{

    OrthographicCamera camera;
    private TiledMap map;
    private TiledMapRenderer renderer;

    private Texture grasstexture;
    private final Texture antTexture = new Texture(Gdx.files.internal("ui/Ant.png"));;
    private final Texture foodTexture = new Texture(Gdx.files.internal("ui/foodkaputt.png"));
    private final Texture obstacleTexture = new Texture(Gdx.files.internal("ui/rock_1.png"));
    private final Texture borderTexture = new Texture(Gdx.files.internal("ui/Border.png"));
    private final Texture antHillTexture = new Texture(Gdx.files.internal("ui/AntHill.png"));

    private final Map gameMap;

    TiledMapTileLayer foodLayer;
    TiledMapTileLayer antLayer;
    TiledMapTileLayer obstacleLayer;
    TextureRegion antRegion = new TextureRegion(antTexture);
    StaticTiledMapTile antTile = new StaticTiledMapTile(antRegion);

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
        TiledMapTileLayer backgroundLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);
        foodLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);
        antLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);
        obstacleLayer = new TiledMapTileLayer(widthInTiles, heightInTiles, TILE_SIZE, TILE_SIZE);

        for(int x = 0; x < widthInTiles; x++) {
            for (int y = 0; y < heightInTiles; y++) {
                TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
                cell.setTile(randomizedGrass());
                backgroundLayer.setCell(x, y, cell);

                for(GameElement element: gameMap.getField(x,y)){
                    if(element instanceof Ant){
                        TiledMapTileLayer.Cell antCell = new TiledMapTileLayer.Cell();
                        antCell.setTile(antTile);
                        antLayer.setCell(x, y, antCell);
                    }
                    if(element instanceof Food){
                        TiledMapTileLayer.Cell foodCell = new TiledMapTileLayer.Cell();
                        foodCell.setTile(foodTile);
                        foodLayer.setCell(x, y, foodCell);
                    }
                    if(element instanceof Obstacle){
                        TiledMapTileLayer.Cell obstacleCell = new TiledMapTileLayer.Cell();
                        obstacleCell.setTile(obstacleTile);
                        obstacleLayer.setCell(x, y, obstacleCell);
                    }
                    if(element instanceof Border){
                        TiledMapTileLayer.Cell borderCell = new TiledMapTileLayer.Cell();
                        borderCell.setTile(borderTile);
                        obstacleLayer.setCell(x, y, borderCell);
                    }
                    if(element instanceof AntHill){
                        TiledMapTileLayer.Cell antHillCell = new TiledMapTileLayer.Cell();
                        antHillCell.setTile(antHillTile);
                        obstacleLayer.setCell(x, y, antHillCell);
                    }
                }
            }
        }

        map.getLayers().add(backgroundLayer);
        map.getLayers().add(foodLayer);
        map.getLayers().add(antLayer);
        map.getLayers().add(obstacleLayer);
        renderer = new OrthogonalTiledMapRenderer(map);
    }

    private StaticTiledMapTile randomizedGrass(){

        int randNum = new Random().nextInt(10);
        TextureRegion grassRegion = null;
        switch (randNum){
            case 1:
                grasstexture = new Texture(Gdx.files.internal("ui/Grass_Variant_1.png"));
                break;
            case 2:
                grasstexture = new Texture(Gdx.files.internal("ui/Grass_Variant_2.png"));
                break;
            case 3:
                grasstexture = new Texture(Gdx.files.internal("ui/Grass_Variant_3.png"));
                break;
            default:
                grasstexture = new Texture(Gdx.files.internal("ui/Grass_Variant_0_Plain.png"));
                break;
        }
        grassRegion = new TextureRegion(grasstexture);
        return new StaticTiledMapTile(grassRegion);

    }

    public void updateMap() {
        // Entferne den alten Ameisenlayer (immer Layer 2)
        map.getLayers().remove(antLayer);
        map.getLayers().remove(foodLayer);

        antLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);
        foodLayer = new TiledMapTileLayer(WIDTH_IN_TILES, HEIGHT_IN_TILES, TILE_SIZE, TILE_SIZE);

        for (int x = 0; x < WIDTH_IN_TILES; x++) {
            for (int y = 0; y < HEIGHT_IN_TILES; y++) {
                for (GameElement element : gameMap.getField(x, y)) {
                    if (element instanceof Ant) {
                        TiledMapTileLayer.Cell antCell = new TiledMapTileLayer.Cell();
                        antCell.setTile(antTile);
                        switch (((Ant) element).getLastMove()){
                            case UP:
                                antCell.setRotation(0);
                                break;
                            case RIGHT:
                                antCell.setRotation(3);
                                break;
                            case LEFT:
                                antCell.setRotation(1);
                                break;
                            case DOWN:
                                antCell.setRotation(2);
                                break;
                        }
                        antLayer.setCell(x, y, antCell);
                    }
                    if(element instanceof Food){
                        TiledMapTileLayer.Cell foodCell = new TiledMapTileLayer.Cell();
                        foodCell.setTile(foodTile);
                        foodLayer.setCell(x, y, foodCell);
                    }
                }
            }
        }

        map.getLayers().add(foodLayer);
        map.getLayers().add(antLayer);
    }
    public void render() {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        camera.update();
        renderer.setView(camera);
        renderer.render();
    }

    public void dispose() {
        grasstexture.dispose();
        map.dispose();
    }
}
