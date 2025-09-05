package ModelTests;

import io.github.antcolony.model.Settings;
import io.github.antcolony.model.AntHill;
import io.github.antcolony.model.AntQueen;
import io.github.antcolony.model.Location;
import io.github.antcolony.model.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AntQueenTests {
    AntHill antHill;
    AntQueen antQueen;
    Location spawnLocation = new Location(0,0);
    Map map = new Map(10,10, true);
    @BeforeEach
    void setup(){
        Settings.setDifficulty(Settings.Difficulty.EASY);
        antHill = new AntHill(spawnLocation, 0, map);
        antQueen = new AntQueen(antHill);
    }
    @Test
    void testEat(){
        //try to eat more than available
        assertEquals(antQueen.eat(1000), Settings.getAnthillFoodStartAmount());
        //try to eat from empty Hill
        assertEquals(antQueen.eat(100), 0);
    }

    @Test
    void testProduceEggs(){
        //try to produce valid amount of eggs
        assertEquals(antQueen.produceEggs(12), 12);
        //try to produce more eggs than possible
        assertEquals(antQueen.produceEggs(5), 3);
    }
}
