package ModelTests;

import io.github.antcolony.exceptions.MapOutOfBoundsException;
import io.github.antcolony.model.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class MapTests {

    Map map = new Map(10,10, true);
    Location outOfBoundsLocation = new Location(-1,-1);
    Location validLocation = new Location(4,5);
    Location borderLocation = new Location(0,0);
    ArrayList<GameElement> emptyGameElementList = new ArrayList<>();



    /**
     * test is dependent on temporary implementation of spawnGameElements, because
     * it checks if there is an ant at the bottom right of the map
     * it is implemented like this because the walking skeleton does not yet have a
     * method for spawning gameElements after the map was initialized
     * */
    @Test
    void testGetField(){
        /*
        * tests if getField throws MapOutOfBoundsException
        * when the handed Location is out of bounds
        */
        assertThrows(MapOutOfBoundsException.class, () -> map.getField(outOfBoundsLocation));

        //test if getField returns correct ArrayLists of GameElements
        assertEquals(map.getField(validLocation), emptyGameElementList);
        assertEquals(map.getField(borderLocation).get(0).getClass(), Border.class);
    }

    @Test
    void testGetPheromones(){
        //place pheromone
        Pheromone pheromone = new Pheromone(new Location(1,1), 22, 1);
        map.getField(1,1).add(pheromone);
        //get pheromone
        assertEquals(map.getPheromones(1,1).get(0), pheromone);
    }
}
