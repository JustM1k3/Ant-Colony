package ModelTests;

import io.github.antcolony.controller.Settings;
import io.github.antcolony.exceptions.OutOfReachException;
import io.github.antcolony.exceptions.TraceAlreadyExistsException;
import io.github.antcolony.exceptions.TraceDoesNotExistException;
import io.github.antcolony.model.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

public class AntTests {

    Map map;
    Location spawnLocation;
    Ant ant;
    @BeforeEach
    void setupTests(){
        Settings.setDifficulty(Settings.Difficulty.EASY);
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

        assertInstanceOf(Border.class, ant.getSurroundings(Surrounding.TOP_LEFT).get(0));
        assertInstanceOf(Border.class, ant.getSurroundings(Surrounding.LEFT).get(0));
        assertInstanceOf(Border.class, ant.getSurroundings(Surrounding.BOTTOM_LEFT).get(0));
        assertInstanceOf(Border.class, ant.getSurroundings(Surrounding.BOTTOM).get(0));
        assertInstanceOf(Border.class, ant.getSurroundings(Surrounding.BOTTOM_RIGHT).get(0));
        assertTrue(ant.getSurroundings(Surrounding.RIGHT).isEmpty());
        assertTrue(ant.getSurroundings(Surrounding.TOP).isEmpty());
        assertInstanceOf(Obstacle.class, ant.getSurroundings(Surrounding.TOP_RIGHT).get(0));
    }

    @Test
    void testGetSurroundingPheromones(){
        List<GameElement> field = map.getField(2, 2);
        field.add(new Pheromone(new Location(2,2), 20, 1));

        List<Pheromone>[][] pheromones = ant.getSurroundingPheromones();
        assertInstanceOf(Pheromone.class, pheromones[2][2].get(0));
    }

    @Test
    void testGetSurroundingPheromonesOfOpponentAnt(){
        Ant ant2 = new Ant(spawnLocation, map, 2);
        Ant ant3 = new Ant(spawnLocation, map, 1);
        List<GameElement> field = map.getField(2, 2);
        field.add(new Pheromone(new Location(2,2), 20, 1));

        List<Pheromone>[][] antView = ant.getSurroundingPheromones();
        List<Pheromone>[][] ant2View = ant2.getSurroundingPheromones();
        List<Pheromone>[][] ant3View = ant3.getSurroundingPheromones();

        // "ant2" can't see the pheromones because they are of the colony of "ant"
        assertEquals(1, antView[2][2].size());
        assertEquals(0, ant2View[2][2].size());
        assertEquals(1, ant3View[2][2].size());

        List<GameElement>[][] antSurroundings = ant.getSurroundings();
        List<GameElement>[][] ant2Surroundings = ant2.getSurroundings();
        List<GameElement>[][] ant3Surroundings = ant3.getSurroundings();

        // the opponent pheromones are also hidden in the surroundings Array of getSurroundings()
        assertEquals(1, antSurroundings[2][2].size());
        assertEquals(0, ant2Surroundings[2][2].size());
        assertEquals(1, ant3Surroundings[2][2].size());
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
        assertEquals(ant.pickUpFood(foodFar), 0);
    }

    @Test
    void testDepositFood(){
    }
}
