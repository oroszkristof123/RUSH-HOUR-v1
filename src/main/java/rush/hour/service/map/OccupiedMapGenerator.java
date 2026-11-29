package rush.hour.service.map;

import rush.hour.model.MapVO;
import rush.hour.model.VehicleVO;

public class OccupiedMapGenerator {
    public boolean[][] generateOccupiedMap(MapVO map, VehicleVO excludedVehicle) {
        int rows = map.getNumberOfRows();
        int cols = map.getNumberOfColumns();
        boolean[][] occupied = new boolean[rows + 2][cols + 2];

        for (int r = 0; r < rows + 2; r++) {
            occupied[r][0] = true;
            occupied[r][cols + 1] = true;
        }
        for (int c = 0; c < cols + 2; c++) {
            occupied[0][c] = true;
            occupied[rows + 1][c] = true;
        }

        for (VehicleVO vehicle : map.getAllVehicles()) {
            if (excludedVehicle != null && excludedVehicle.equals(vehicle)) {
                continue;
            }
            for (int[] cell : vehicle.getOccupiedCells()) {
                int r = cell[0] + 1;
                int c = cell[1] + 1;
                if (r >= 0 && r < rows + 2 && c >= 0 && c < cols + 2) {
                    occupied[r][c] = true;
                }
            }
        }
        return occupied;
    }
}