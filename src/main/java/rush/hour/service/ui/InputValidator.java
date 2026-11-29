package rush.hour.service.ui;

import rush.hour.model.GameState;
import rush.hour.model.InputType;
import rush.hour.service.ui.printer.ConsolePrinter;
import rush.hour.service.ui.reader.ConsoleReader;

public class InputValidator {
    private final ConsoleReader reader;
    private final ConsolePrinter printer;

    public InputValidator(ConsoleReader reader, ConsolePrinter printer) {
        this.reader = reader;
        this.printer = printer;
    }

    public String getValidInput(GameState state, InputType type) {
        while (true) {
            if (type == InputType.NAME) {
                printer.printMessage("Enter your username:");
                String input = reader.readLine().trim();
                if (!input.isEmpty()) {
                    return input;
                }
                printer.printMessage("Username cannot be empty!");
            } else if (type == InputType.BEFORE_GAME_CHOICE) {
                printer.printMessage("\nWhat do you want to do?");
                printer.printMessage("1. Play game.");
                printer.printMessage("2. Load previous game. [NOT AVAILABLE]");
                printer.printMessage("3. Show leaderboard. [NOT AVAILABLE]");
                String input = reader.readLine().trim();
                if ("1".equals(input)) {
                    return input;
                }
                printer.printMessage("Invalid choice! Please select 1.");
            } else if (type == InputType.IN_GAME_CHOICE) {
                printer.printMessage("Make your move! (Format: [From] [To], e.g. e3 e4)");
                printer.printMessage("quit) Quit the game.");
                String input = reader.readLine().trim().toLowerCase().replaceAll("\\s+", " ");
                if ("quit".equals(input) || input.matches("^[a-z][1-9][0-9]* [a-z][1-9][0-9]*$")) {
                    return input;
                }
                printer.printMessage("Invalid format! Example: e3 e4 or quit");
            }
        }
    }
}