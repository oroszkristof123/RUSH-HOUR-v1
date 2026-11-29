package rush.hour.engine;

public interface Game {
    void init();
    boolean getGameRunning();
    void processInput();
    void update();
    void render();
    void terminate();
}