package ModelTests;
import io.github.antcolony.model.*;
import org.junit.jupiter.api.*;

public class AntTests {
    Map map = new Map(10,10);
    Location spawnLocation = new Location(0,0);
    Ant ant = new Ant(spawnLocation, map, 1);

    @Test
    void testMoveInDirection(){

    }

}
