package rush.hour.service.ui.printer;

public class ConsolePrinter {
    public void printMessage(String message) {
        System.out.println(message);
    }

    public void printError(String message) {
        System.out.println("[ERROR] " + message);
    }
}