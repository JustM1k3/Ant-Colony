import io.github.antcolony.model.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class AntTests {
    Map map = new Map(10,10);
    Location spawnLocation = new Location(0,0);
    Ant ant = new Ant(spawnLocation, map, 1);

    @Test
    void testMoveInDirection(){
        int yCoordinateBeforeMoving = ant.getLocation().getyCoordinate();
        assertTrue(ant.moveInDirection(Direction.UP));
        int yCoordinateAfterMoving = ant.getLocation().getyCoordinate();
        assertEquals(yCoordinateBeforeMoving, yCoordinateAfterMoving);
        assertFalse(ant.moveInDirection(Direction.DOWN));


    }

}
