package rush.hour.engine;

import java.io.InputStream;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rush.hour.config.GameConfig;
import rush.hour.event.GameEvent;
import rush.hour.event.GameEventPublisher;
import rush.hour.event.GameEventType;
import rush.hour.model.GameState;
import rush.hour.model.InputType;
import rush.hour.model.MapVO;
import rush.hour.model.MoveVO;
import rush.hour.model.VehicleVO;
import rush.hour.service.ai.RandomAIMoveGenerator;
import rush.hour.service.exception.MovementValidatorException;
import rush.hour.service.map.MapGenerator;
import rush.hour.service.map.MapParser;
import rush.hour.service.map.ScannerMapReader;
import rush.hour.service.ui.InputValidator;
import rush.hour.service.ui.printer.ConsolePrinter;
import rush.hour.service.ui.printer.MapPrinter;
import rush.hour.service.ui.printer.MapPrinterInterface;
import rush.hour.service.ui.reader.ConsoleReader;
import rush.hour.service.ui.reader.ScannerConsoleReader;
import rush.hour.service.validator.MoveValidator;

public class RushHour implements Game {
    private static final Logger LOGGER = LoggerFactory.getLogger(RushHour.class);

    private GameConfig config;
    private GameEventPublisher publisher;
    private ConsolePrinter consolePrinter;
    private MapPrinterInterface mapPrinter;
    private ConsoleReader consoleReader;
    private InputValidator inputValidator;
    private MoveValidator moveValidator;
    private RandomAIMoveGenerator aiMoveGenerator;
    private MapVO map;

    private GameState gameState;
    private boolean gameStillRunning;
    private String username;
    private String moveChoice;

    @Override
    public void init() {
        config = GameConfig.getInstance();
        publisher = new GameEventPublisher();
        publisher.addListener(event -> LOGGER.info("[{}] {}", event.type(), event.message()));

        consolePrinter = new ConsolePrinter();
        mapPrinter = new MapPrinter();
        consoleReader = new ScannerConsoleReader(new Scanner(System.in));
        inputValidator = new InputValidator(consoleReader, consolePrinter);
        moveValidator = new MoveValidator();
        aiMoveGenerator = new RandomAIMoveGenerator(new Random());

        try {
            publisher.publish(new GameEvent(GameEventType.INFO, "Reading map from file"));
            InputStream stream = RushHour.class.getResourceAsStream(config.getDefaultMapPath());
            if (stream == null) {
                throw new IllegalStateException("Map file not found in resources.");
            }
            ScannerMapReader mapReader = new ScannerMapReader(new Scanner(stream));
            List<String> rawMap = mapReader.readMap();

            publisher.publish(new GameEvent(GameEventType.INFO, "Parsing map"));
            MapParser mapParser = new MapParser(
                    config.getNumberOfRows(),
                    config.getNumberOfColumns(),
                    config.getWallSize()
            );
            map = mapParser.parseMap(rawMap);
        } catch (Exception e) {
            publisher.publish(new GameEvent(GameEventType.WARN,
                    "Failed to load map file (" + e.getMessage() + "), loading default map."));
            map = new MapGenerator().generateDefaultMap(
                    config.getNumberOfRows(),
                    config.getNumberOfColumns()
            );
        }

        gameState = GameState.STATE_BEFORE_GAME;
        gameStillRunning = true;

        consolePrinter.printMessage("Welcome to the Rush Hour game!");
        username = inputValidator.getValidInput(gameState, InputType.NAME);
        publisher.publish(new GameEvent(GameEventType.INFO, "Player joined: " + username));
    }

    @Override
    public boolean getGameRunning() {
        return gameStillRunning;
    }

    @Override
    public void processInput() {
        if (gameState == GameState.STATE_BEFORE_GAME) {
            String choice = inputValidator.getValidInput(gameState, InputType.BEFORE_GAME_CHOICE);
            if ("1".equals(choice)) {
                gameState = GameState.STATE_IN_GAME;
                moveChoice = null;
                mapPrinter.printMap(map);
            } else {
                gameStillRunning = false;
            }
        } else if (gameState == GameState.STATE_IN_GAME) {
            moveChoice = inputValidator.getValidInput(gameState, InputType.IN_GAME_CHOICE);
        }
    }

    @Override
    public void update() {
        if (gameState != GameState.STATE_IN_GAME || moveChoice == null) {
            return;
        }

        if ("quit".equalsIgnoreCase(moveChoice)) {
            gameStillRunning = false;
            gameState = GameState.STATE_END_GAME;
            return;
        }

        try {
            MoveVO playerMove = parseMoveChoice(moveChoice);
            moveValidator.validateMove(map, playerMove);

            VehicleVO movedPlayerVehicle = playerMove.getVehicle()
                    .withHeadPosition(playerMove.getTargetRow(), playerMove.getTargetColumn());
            map.updateVehicle(playerMove.getVehicle(), movedPlayerVehicle);
            publisher.publish(new GameEvent(GameEventType.MOVE_MADE, "Player move: " + moveChoice));

            if (checkWin()) {
                return;
            }

            performAiTurn();
            checkWin();
        } catch (MovementValidatorException e) {
            consolePrinter.printMessage(e.getMessage());
        }
    }

    private MoveVO parseMoveChoice(String input) throws MovementValidatorException {
        String[] parts = input.split("\\s+");
        if (parts.length != 2) {
            throw new MovementValidatorException("Invalid move format! Use: e3 e4");
        }
        int[] from = parseCoordinate(parts[0]);
        int[] to = parseCoordinate(parts[1]);

        VehicleVO vehicle = map.findVehicleByHead(from[0], from[1]);
        if (vehicle == null) {
            throw new MovementValidatorException("No vehicle head found at " + parts[0]);
        }

        return MoveVO.builder()
                .withVehicle(vehicle)
                .withTargetRow(to[0])
                .withTargetColumn(to[1])
                .build();
    }

    private int[] parseCoordinate(String coord) throws MovementValidatorException {
        try {
            int col = coord.charAt(0) - 'a';
            int row = Integer.parseInt(coord.substring(1)) - 1;
            return new int[]{row, col};
        } catch (NumberFormatException e) {
            throw new MovementValidatorException("Invalid coordinate: " + coord);
        }
    }

    private void performAiTurn() {
        int attempts = 0;
        while (attempts < 200) {
            attempts++;
            try {
                MoveVO aiMove = aiMoveGenerator.generateMove(map);
                moveValidator.validateMove(map, aiMove);

                VehicleVO movedAiVehicle = aiMove.getVehicle()
                        .withHeadPosition(aiMove.getTargetRow(), aiMove.getTargetColumn());
                map.updateVehicle(aiMove.getVehicle(), movedAiVehicle);

                String fromStr = formatCoordinate(
                        aiMove.getVehicle().getHeadVerticalPosition(),
                        aiMove.getVehicle().getHeadHorizontalPosition());
                String toStr = formatCoordinate(aiMove.getTargetRow(), aiMove.getTargetColumn());
                consolePrinter.printMessage("AI moved: " + fromStr + " " + toStr);
                publisher.publish(new GameEvent(GameEventType.MOVE_MADE,
                        "AI move: " + fromStr + " " + toStr));
                return;
            } catch (MovementValidatorException ignored) {
                
            }
        }
        consolePrinter.printMessage("AI could not make a valid move.");
    }

    private String formatCoordinate(int row, int col) {
        return "" + (char) ('a' + col) + (row + 1);
    }

    private boolean checkWin() {
        VehicleVO playerCar = map.getPlayerCar();
        if (playerCar.getHeadVerticalPosition() == map.getPlayerExit().getRow()
                && playerCar.getHeadHorizontalPosition() == map.getPlayerExit().getColumn()) {
            mapPrinter.printMap(map);
            consolePrinter.printMessage("Congratulations " + username + "! You won the game!");
            publisher.publish(new GameEvent(GameEventType.GAME_ENDED, "Player won: " + username));
            gameState = GameState.STATE_END_GAME;
            gameStillRunning = false;
            return true;
        }

        VehicleVO aiCar = map.getAiCar();
        if (aiCar.getHeadVerticalPosition() == map.getAiExit().getRow()
                && aiCar.getHeadHorizontalPosition() == map.getAiExit().getColumn()) {
            mapPrinter.printMap(map);
            consolePrinter.printMessage("AI won the game!");
            publisher.publish(new GameEvent(GameEventType.GAME_ENDED, "AI won"));
            gameState = GameState.STATE_END_GAME;
            gameStillRunning = false;
            return true;
        }
        return false;
    }

    @Override
    public void render() {
        if (gameState == GameState.STATE_IN_GAME) {
            mapPrinter.printMap(map);
        }
    }

    @Override
    public void terminate() {
        consolePrinter.printMessage("Thanks for playing, " + username + "!");
        consoleReader.close();
    }
}