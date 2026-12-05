package carl.lightrace;

import java.util.List;

public final class LevelSystem {
    private static final List<String> SCREENS = List.of(
            "Level1", "Level2", "Level3", "Level4", "Level5",
            "Level6", "Level7", "Level8", "Level9", "Level10");

    private static int highestUnlocked = 1;

    private LevelSystem() { }

    public static boolean isUnlocked(int number) {
        return number >= 1 && number <= highestUnlocked;
    }

    public static void completeLevel(int number) {
        highestUnlocked = Math.max(highestUnlocked, Math.min(number + 1, SCREENS.size()));
    }

    public static int totalLevels() {
        return SCREENS.size();
    }

    public static String screenAt(int number) {
        return (number >= 1 && number <= SCREENS.size()) ? SCREENS.get(number - 1) : null;
    }

    public static String nextScreen(int number) {
        return screenAt(number + 1);
    }
}