package rush.hour.service.validator;

import rush.hour.model.MapVO;
import rush.hour.model.MoveVO;
import rush.hour.model.Orientation;
import rush.hour.model.VehicleVO;
import rush.hour.service.exception.MovementValidatorException;
import rush.hour.service.map.OccupiedMapGenerator;

public class MoveValidator {
    private final OccupiedMapGenerator occupiedMapGenerator = new OccupiedMapGenerator();

    public void validateMove(MapVO map, MoveVO move) throws MovementValidatorException {
        if (map == null || move == null || move.getVehicle() == null) {
            throw new MovementValidatorException("Move not possible");
        }

        VehicleVO vehicle = move.getVehicle();
        int startRow = vehicle.getHeadVerticalPosition();
        int startCol = vehicle.getHeadHorizontalPosition();
        int targetRow = move.getTargetRow();
        int targetCol = move.getTargetColumn();

        if (vehicle.getOrientation() == Orientation.HORIZONTAL && startRow != targetRow) {
            throw new MovementValidatorException("Move not possible");
        }
        if (vehicle.getOrientation() == Orientation.VERTICAL && startCol != targetCol) {
            throw new MovementValidatorException("Move not possible");
        }

        int steps = Math.abs(targetRow - startRow) + Math.abs(targetCol - startCol);
        if (steps != 1) {
            throw new MovementValidatorException("You can only move 1 coordinate at a time!");
        }

        boolean[][] occupiedMap = occupiedMapGenerator.generateOccupiedMap(map, vehicle);

        for (int[] cell : vehicle.getOccupiedCellsAt(targetRow, targetCol)) {
            int checkR = cell[0] + 1;
            int checkC = cell[1] + 1;
            if (checkR < 0 || checkR >= occupiedMap.length
                    || checkC < 0 || checkC >= occupiedMap[0].length
                    || occupiedMap[checkR][checkC]) {
                throw new MovementValidatorException("Move not possible");
            }
        }
    }
}