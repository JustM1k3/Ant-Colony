package ModelTests;

import io.github.antcolony.controller.Settings;
import io.github.antcolony.exceptions.MapOutOfBoundsException;
import io.github.antcolony.model.AntHill;
import io.github.antcolony.model.AntQueen;
import io.github.antcolony.model.Location;
import io.github.antcolony.model.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class AntHillTests {
    AntHill antHill;
    Location spawnLocation = new Location(0,0);
    Map map = new Map(10,10, true);
    @BeforeEach
    void setup(){
        Settings.setDifficulty(Settings.Difficulty.easy);
        antHill = new AntHill(spawnLocation, 0, map);
    }
    @Test
    void testDepositFood(){
        //deposit 100 food
        antHill.depositFood(100);
        assertEquals(antHill.getFoodStore(), AntHill.FOOD_START_AMOUNT + 100);
    }

    @Test
    void testUseFood(){
        //use valid amount of food
        assertEquals(antHill.useFood(250), 250);
        //try to use more food than available
        assertEquals(antHill.useFood(100), 50);
    }
}
