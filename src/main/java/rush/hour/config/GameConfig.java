package rush.hour.config;

public final class GameConfig {
    private static GameConfig instance;

    private final int numberOfRows = 6;
    private final int numberOfColumns = 12;
    private final int wallSize = 2;
    private final String defaultMapPath = "/map.txt";

    private GameConfig() {
    }

    public static synchronized GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    public int getNumberOfRows() {
        return numberOfRows;
    }

    public int getNumberOfColumns() {
        return numberOfColumns;
    }

    public int getWallSize() {
        return wallSize;
    }

    public String getDefaultMapPath() {
        return defaultMapPath;
    }
}