package ModelTests;

import io.github.antcolony.model.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class AntTests {
    Map map = new Map(10,10);
    Location spawnLocation = new Location(0,0);
    Ant ant = new Ant(spawnLocation, map, 1);

    @Test
    void testMoveInDirection(){
        //test move validation by comparing Y coordinate before and after an invalid move
        int yCoordinateBeforeMoving = ant.getLocation().getyCoordinate();
        assertTrue(ant.moveInDirection(Direction.UP));
        int yCoordinateAfterMoving = ant.getLocation().getyCoordinate();
        assertEquals(yCoordinateBeforeMoving, yCoordinateAfterMoving);

        //test if ant can only move once a turn
        assertFalse(ant.moveInDirection(Direction.DOWN));
        ant.resetHasMoved();

        //test if ant.resetHasMoved works
        assertTrue(ant.moveInDirection(Direction.DOWN));
    }

}
