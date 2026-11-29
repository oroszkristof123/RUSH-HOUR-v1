package rush.hour.service.ui.printer;

import java.util.List;
import rush.hour.model.MapVO;
import rush.hour.model.VehicleVO;

public class MapPrinter implements MapPrinterInterface {
    @Override
    public void printMap(MapVO map) {
        int rows = map.getNumberOfRows();
        int cols = map.getNumberOfColumns();
        char[][] grid = new char[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = '.';
            }
        }

        for (VehicleVO vehicle : map.getAllVehicles()) {
            List<int[]> cells = vehicle.getOccupiedCells();
            for (int i = 0; i < cells.size(); i++) {
                int r = cells.get(i)[0];
                int c = cells.get(i)[1];
                grid[r][c] = (i == 0) ? vehicle.getHeadSymbol() : vehicle.getBodySymbol();
            }
        }

        System.out.print("\n    ");
        for (int c = 0; c < cols; c++) {
            System.out.print((char) ('a' + c) + " ");
        }
        System.out.println();

        for (int r = 0; r < rows; r++) {
            char leftBorder = (map.getAiExit() != null && map.getAiExit().getRow() == r) ? '<' : ' ';
            char rightBorder = (map.getPlayerExit() != null && map.getPlayerExit().getRow() == r)
                    ? '>' : ' ';

            System.out.printf("%2d %c", r + 1, leftBorder);
            for (int c = 0; c < cols; c++) {
                System.out.print(grid[r][c] + " ");
            }
            System.out.println(rightBorder);
        }
        System.out.println();
    }
}