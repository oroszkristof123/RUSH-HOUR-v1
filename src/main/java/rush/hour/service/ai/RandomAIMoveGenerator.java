package rush.hour.service.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import rush.hour.model.MapVO;
import rush.hour.model.MoveVO;
import rush.hour.model.Orientation;
import rush.hour.model.VehicleVO;

public class RandomAIMoveGenerator {
    private final Random random;

    public RandomAIMoveGenerator(Random random) {
        this.random = random;
    }

    public MoveVO generateMove(MapVO map) {
        List<VehicleVO> candidates = new ArrayList<>(map.getObstacles());
        if (map.getAiCar() != null) {
            candidates.add(map.getAiCar());
        }

        VehicleVO chosen = candidates.get(random.nextInt(candidates.size()));
        int delta = random.nextBoolean() ? 1 : -1;
        int targetRow = chosen.getHeadVerticalPosition();
        int targetCol = chosen.getHeadHorizontalPosition();

        if (chosen.getOrientation() == Orientation.HORIZONTAL) {
            targetCol += delta;
        } else {
            targetRow += delta;
        }

        return MoveVO.builder()
                .withVehicle(chosen)
                .withTargetRow(targetRow)
                .withTargetColumn(targetCol)
                .build();
    }
}