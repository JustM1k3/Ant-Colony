package ModelTests;

import io.github.antcolony.model.Location;
import io.github.antcolony.model.Pheromone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LocationTests {
    Location location1 = new Location(0,0);
    Location location2 = new Location(5,5);
    Location location3 = new Location(0,5);
    @Test
    void testGetDistance(){
        //amount of steps until one GameElement can reach another
        assertEquals(location1.getDistance(location3), 4);

        //diagonal distance
        assertEquals(location1.getDistance(location2), 9);
    }
}
