package ModelTests;

import io.github.antcolony.model.Location;
import io.github.antcolony.model.Pheromone;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
public class PheromoneTest {

    Pheromone pheromone = new Pheromone(new Location(0,0), 20, 1);
    @Test
    void testDilute(){
        pheromone.dilute();
        assertEquals(pheromone.getCurrentIntensity(), Pheromone.INITIAL_INTENSITY - Pheromone.DILUTION_RATE);
    }
}
