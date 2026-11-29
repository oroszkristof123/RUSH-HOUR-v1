package rush.hour.engine;

public class GameEngine {
    private final Game game;

    public GameEngine(Game game) {
        this.game = game;
    }

    public void run() {
        game.init();
        while (game.getGameRunning()) {
            game.processInput();
            game.update();
            game.render();
        }
        game.terminate();
    }
}