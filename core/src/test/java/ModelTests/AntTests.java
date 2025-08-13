package ModelTests;

import io.github.antcolony.model.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class AntTests {
    Map map = new Map(10,10, true);
    Location spawnLocation = new Location(1,1);
    Ant ant = new Ant(spawnLocation, map, 1);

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

}
