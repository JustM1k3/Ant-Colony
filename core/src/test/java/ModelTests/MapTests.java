package ModelTests;

import io.github.antcolony.exceptions.MapOutOfBoundsException;
import io.github.antcolony.model.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

public class MapTests {

    Map map = new Map(10,10);
    Location outOfBoundsLocation = new Location(-1,-1);
    Location validLocation = new Location(5,5);
    ArrayList<GameElement> gameElementList = new ArrayList<>();

    @BeforeEach
    void setupMap(){

    }
    @Test
    void testGetField(){
        /*
        * tests if getField throws MapOutOfBoundsException
        * when the handed Location is out of bounds
        */
        assertThrows(MapOutOfBoundsException.class, () -> map.getField(outOfBoundsLocation));

        //test if getField returns correct ArrayLists of GameElements
        assertEquals(map.getField(validLocation), gameElementList);

        gameElementList.add(new Ant(validLocation, map, 1));
    }

}
