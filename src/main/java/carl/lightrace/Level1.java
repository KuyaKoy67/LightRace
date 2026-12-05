package carl.lightrace;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Level 1: data lives here, graphics live in Level1.fxml. */
public class Level1 extends LevelBase {

    @Override
    protected Level createLevel() {
        Map<String, Integer> tools = new HashMap<>();
        tools.put("StraightMirror", 1);

        return new Level(
                1, "Straight Shot",
                50.0, 200.0,      // source
                1.0, 0.0,         // direction
                550.0, 200.0,     // goal
                25.0,             // goal radius
                List.of(), List.of(), tools);
    }
}