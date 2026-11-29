package rush.hour.service.map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rush.hour.model.ExitVO;
import rush.hour.model.MapVO;
import rush.hour.model.Orientation;
import rush.hour.model.VehicleVO;

class OccupiedMapGeneratorTest {
    private OccupiedMapGenerator underTest;
    private VehicleVO playerCar;
    private VehicleVO aiCar;
    private MapVO map;

    @BeforeEach
    void setUp() {
        underTest = new OccupiedMapGenerator();

        playerCar = VehicleVO.builder()
                .withHeadHorizontalPosition(2)
                .withHeadVerticalPosition(2)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .build();

        aiCar = VehicleVO.builder()
                .withHeadHorizontalPosition(9)
                .withHeadVerticalPosition(3)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .build();

        map = MapVO.builder()
                .withNumberOfRows(6)
                .withNumberOfColumns(12)
                .withPlayerExit(ExitVO.builder().withRow(2).withColumn(11).build())
                .withAiExit(ExitVO.builder().withRow(3).withColumn(0).build())
                .withPlayerCar(playerCar)
                .withAiCar(aiCar)
                .withObstacles(List.of())
                .build();
    }

    @Test
    @DisplayName("Should mark borders and all vehicles as occupied when excluded vehicle is null")
    void testMarksBordersAndVehicles() {
        boolean[][] result = underTest.generateOccupiedMap(map, null);

        assertTrue(result[0][0]);
        assertTrue(result[7][13]);
        assertTrue(result[3][3]);
        assertTrue(result[3][2]);
        assertFalse(result[1][1]);
    }

    @Test
    @DisplayName("Should leave excluded vehicle positions free when a vehicle is excluded")
    void testExcludesSpecifiedVehicle() {
        boolean[][] result = underTest.generateOccupiedMap(map, playerCar);

        assertFalse(result[3][3]);
        assertFalse(result[3][2]);
        assertTrue(result[4][10]);
    }
}