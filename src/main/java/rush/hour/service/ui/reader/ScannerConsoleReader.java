package rush.hour.service.ui.reader;

import java.util.Scanner;

public class ScannerConsoleReader implements ConsoleReader {
    private final Scanner scanner;

    public ScannerConsoleReader(Scanner scanner) {
        this.scanner = scanner;
    }

    @Override
    public String readLine() {
        return scanner.nextLine();
    }

    @Override
    public void close() {
        scanner.close();
    }
}