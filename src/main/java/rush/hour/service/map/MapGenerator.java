package rush.hour.service.map;

import java.util.List;
import rush.hour.model.ExitVO;
import rush.hour.model.MapVO;
import rush.hour.model.Orientation;
import rush.hour.model.VehicleVO;

public class MapGenerator {
    public MapVO generateDefaultMap(int rows, int cols) {
        VehicleVO playerCar = VehicleVO.builder()
                .withHeadVerticalPosition(2)
                .withHeadHorizontalPosition(2)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .withHeadAtEnd(true)
                .withHeadSymbol('P')
                .withBodySymbol('p')
                .build();

        VehicleVO aiCar = VehicleVO.builder()
                .withHeadVerticalPosition(3)
                .withHeadHorizontalPosition(9)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .withHeadAtEnd(false)
                .withHeadSymbol('E')
                .withBodySymbol('e')
                .build();

        VehicleVO obstacle1 = VehicleVO.builder()
                .withHeadVerticalPosition(3)
                .withHeadHorizontalPosition(4)
                .withLength(3)
                .withOrientation(Orientation.VERTICAL)
                .withHeadAtEnd(true)
                .withHeadSymbol('H')
                .withBodySymbol('h')
                .build();

        VehicleVO obstacle2 = VehicleVO.builder()
                .withHeadVerticalPosition(1)
                .withHeadHorizontalPosition(7)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .withHeadAtEnd(true)
                .withHeadSymbol('V')
                .withBodySymbol('v')
                .build();

        return MapVO.builder()
                .withNumberOfRows(rows)
                .withNumberOfColumns(cols)
                .withPlayerExit(ExitVO.builder().withRow(2).withColumn(cols - 1).build())
                .withAiExit(ExitVO.builder().withRow(3).withColumn(0).build())
                .withPlayerCar(playerCar)
                .withAiCar(aiCar)
                .withObstacles(List.of(obstacle1, obstacle2))
                .build();
    }
}