package rush.hour;

import rush.hour.engine.GameEngine;
import rush.hour.engine.RushHour;

public class Main {
    public static void main(String[] args) {
        RushHour rushHour = new RushHour();
        GameEngine gameEngine = new GameEngine(rushHour);
        gameEngine.run();
    }
}