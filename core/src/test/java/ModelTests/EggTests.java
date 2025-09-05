package ModelTests;

import io.github.antcolony.model.Egg;
import io.github.antcolony.model.Settings;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EggTests extends FoodTests {

    Egg egg = new Egg();
    @Test
    void testHatch(){
        //test hatching
        assertFalse(egg.hatch());

        //get to hatching
        for(int i = 0; i < Settings.getEggHatchTime()-2; i++){
            assertFalse(egg.hatch());
        }

        //age reaches HATCH_TIME
        assertTrue(egg.hatch());
    }
}
