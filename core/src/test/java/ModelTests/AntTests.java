package ModelTests;

import io.github.antcolony.controller.Settings;
import io.github.antcolony.exceptions.OutOfReachException;
import io.github.antcolony.exceptions.TraceAlreadyExistsException;
import io.github.antcolony.exceptions.TraceDoesNotExistException;
import io.github.antcolony.model.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class AntTests {

    Map map;
    Location spawnLocation;
    Ant ant;
    @BeforeEach
    void setupTests(){
        Settings.setDifficulty(Settings.Difficulty.easy);
        map = new Map(10,10, true);
        spawnLocation = new Location(1,1);
        ant = new Ant(spawnLocation, map, 1);
    }

    @Test
    void testMoveInDirection(){
        //test move validation by comparing Y coordinate before and after an invalid move
        int yCoordinateBeforeMoving = ant.getLocation().getYCoordinate();
        assertFalse(ant.moveInDirection(Direction.DOWN));
        int yCoordinateAfterMoving = ant.getLocation().getYCoordinate();
        assertEquals(yCoordinateBeforeMoving, yCoordinateAfterMoving);

        //test if ant can move after invalid move
        assertTrue(ant.moveInDirection(Direction.UP));

        //test if ant can only move once a turn
        assertFalse(ant.moveInDirection(Direction.UP));
        ant.resetHasMoved();

        //test if resetHasMoved() works
        assertTrue(ant.moveInDirection(Direction.UP));
    }

    @Test
    void testGetSurroundings(){
        List<GameElement> field = map.getField(2, 2);
        field.add(new Obstacle(new Location(2,2)));

        assertInstanceOf(Border.class, ant.getSurroundings(Direction.TOP_LEFT).get(0));
        assertInstanceOf(Border.class, ant.getSurroundings(Direction.LEFT).get(0));
        assertInstanceOf(Border.class, ant.getSurroundings(Direction.BOTTOM_LEFT).get(0));
        assertInstanceOf(Border.class, ant.getSurroundings(Direction.DOWN).get(0));
        assertInstanceOf(Border.class, ant.getSurroundings(Direction.BOTTOM_RIGHT).get(0));
        assertTrue(ant.getSurroundings(Direction.RIGHT).isEmpty());
        assertTrue(ant.getSurroundings(Direction.UP).isEmpty());
        assertInstanceOf(Obstacle.class, ant.getSurroundings(Direction.TOP_RIGHT).get(0));
    }

    @Test
    void testGetSurroundingPheromones(){
        List<GameElement> field = map.getField(2, 2);
        field.add(new Pheromone(new Location(2,2), 20));

        List<Pheromone>[][] pheromones = ant.getSurroundingPheromones();
        assertInstanceOf(Pheromone.class, pheromones[2][2].get(0));
    }

    @Test
    void testCreateNewPheromoneTrace(){
        //create pheromoneTrace with ID 20
        ant.createNewPheromoneTrace(20);

        //try to create a trace with the same ID
        assertThrows(TraceAlreadyExistsException.class, () -> ant.createNewPheromoneTrace(20));
    }

    @Test
    void testAddPheromone(){
        //new trace
        ant.createNewPheromoneTrace(20);

        //add pheromone
        ant.addPheromone(20);

        //check if there is a pheromone with id=20 on the ants field
        assertEquals(map.getPheromones(spawnLocation.getXCoordinate(), spawnLocation.getYCoordinate()).get(0).getPheromoneTraceId(), 20);

        //try to add a pheromone to a trace that does not exist
        assertThrows(TraceDoesNotExistException.class, () -> ant.addPheromone(21));
    }

    @Test
    void testPickUpFood(){
        //food in range
        Food foodClose = new Food(new Location(spawnLocation.getXCoordinate(), spawnLocation.getYCoordinate()+1),30);
        //food out of range
        Food foodFar = new Food(new Location(spawnLocation.getXCoordinate(), spawnLocation.getYCoordinate()+5),30);

        //test if pickUpFood works
        assertEquals(ant.pickUpFood(foodClose), Ant.MAX_CARRY_CAPACITY);

        //ant capacity full
        assertEquals(ant.pickUpFood(foodClose), 0);

        //reset ant
        ant = new Ant(spawnLocation, map, 1);

        //take out rest
        assertEquals(ant.pickUpFood(foodClose), 10);

        //food out of range
        assertThrows(OutOfReachException.class, () -> ant.pickUpFood(foodFar));
    }

    @Test
    void testDepositFood(){
    }
}
