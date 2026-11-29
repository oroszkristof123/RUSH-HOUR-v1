package rush.hour.service.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ScannerMapReader {
    private final Scanner scanner;

    public ScannerMapReader(Scanner scanner) {
        this.scanner = scanner;
    }

    public List<String> readMap() {
        List<String> lines = new ArrayList<>();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                lines.add(line);
            }
        }
        return lines;
    }
}