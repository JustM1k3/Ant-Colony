package ModelTests;

import io.github.antcolony.model.Food;
import io.github.antcolony.model.Location;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FoodTests {

    private static final int START_AMOUNT = 200;
    Food food;
    @BeforeEach
    void setup(){
        food = new Food(new Location(0,0), START_AMOUNT);
    }

    @Test
    void testReduceFood(){
        food.reduceFood(20);

        //check amount after reduce
        assertEquals(food.getFoodAmount(), 180);

        //check returned amount
        assertEquals(food.reduceFood(50), 50);

        //take out too much
        assertEquals(food.reduceFood(150), 130);
    }
}
