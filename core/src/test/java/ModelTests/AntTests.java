package ModelTests;

import io.github.antcolony.exceptions.TraceAlreadyExistsException;
import io.github.antcolony.exceptions.TraceDoesNotExistException;
import io.github.antcolony.model.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class AntTests {

    Map map;
    Location spawnLocation;
    Ant ant;
    @BeforeEach
    void setupTests(){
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
    }

    @Test
    void testGetSurroundingPheromones(){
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
        assertEquals(ant.pickUpFood(foodClose), 20);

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
        //different AntHills
        AntHill antHillClose = new AntHill(new Location(spawnLocation.getXCoordinate(), spawnLocation.getYCoordinate()+1),1, map);
        AntHill antHillFar = new AntHill(new Location(spawnLocation.getXCoordinate(), spawnLocation.getYCoordinate()+5),1, map);



    }
}
