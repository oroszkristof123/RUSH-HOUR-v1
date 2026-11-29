package rush.hour.service.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import rush.hour.model.ExitVO;
import rush.hour.model.MapVO;
import rush.hour.model.MoveVO;
import rush.hour.model.Orientation;
import rush.hour.model.VehicleVO;
import rush.hour.service.exception.MovementValidatorException;

class MoveValidatorTest {
    private MoveValidator moveValidator;
    private VehicleVO horizontalCar;
    private VehicleVO verticalCar;
    private VehicleVO playerCar;
    private VehicleVO aiCar;
    private MapVO map;

    @BeforeEach
    void setUp() {
        moveValidator = new MoveValidator();

        horizontalCar = VehicleVO.builder()
                .withHeadHorizontalPosition(3)
                .withHeadVerticalPosition(1)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .build();

        verticalCar = VehicleVO.builder()
                .withHeadHorizontalPosition(6)
                .withHeadVerticalPosition(3)
                .withLength(2)
                .withOrientation(Orientation.VERTICAL)
                .build();

        playerCar = VehicleVO.builder()
                .withHeadHorizontalPosition(2)
                .withHeadVerticalPosition(4)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .build();

        aiCar = VehicleVO.builder()
                .withHeadHorizontalPosition(9)
                .withHeadVerticalPosition(5)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .build();

        map = MapVO.builder()
                .withNumberOfRows(6)
                .withNumberOfColumns(12)
                .withPlayerExit(ExitVO.builder().withRow(4).withColumn(11).build())
                .withAiExit(ExitVO.builder().withRow(5).withColumn(0).build())
                .withPlayerCar(playerCar)
                .withAiCar(aiCar)
                .withObstacles(Collections.emptyList())
                .build();
    }

    @Test
    @DisplayName("Should allow horizontal vehicle to move 1 step right and left when clear")
    void testValidHorizontalMoveWhenPathIsClear() {
        MoveVO moveRight = MoveVO.builder()
                .withVehicle(horizontalCar)
                .withTargetRow(1)
                .withTargetColumn(4)
                .build();

        MoveVO moveLeft = MoveVO.builder()
                .withVehicle(horizontalCar)
                .withTargetRow(1)
                .withTargetColumn(2)
                .build();

        assertDoesNotThrow(() -> moveValidator.validateMove(map, moveRight));
        assertDoesNotThrow(() -> moveValidator.validateMove(map, moveLeft));
    }

    @Test
    @DisplayName("Should allow vertical vehicle to move 1 step down and up when clear")
    void testValidVerticalMoveWhenPathIsClear() {
        MoveVO moveDown = MoveVO.builder()
                .withVehicle(verticalCar)
                .withTargetRow(4)
                .withTargetColumn(6)
                .build();

        MoveVO moveUp = MoveVO.builder()
                .withVehicle(verticalCar)
                .withTargetRow(2)
                .withTargetColumn(6)
                .build();

        assertDoesNotThrow(() -> moveValidator.validateMove(map, moveDown));
        assertDoesNotThrow(() -> moveValidator.validateMove(map, moveUp));
    }

    @Test
    @DisplayName("Should throw MovementValidatorException when moving more than 1 step")
    void testMoreThanOneStepThrowsException() {
        MoveVO longMove = MoveVO.builder()
                .withVehicle(horizontalCar)
                .withTargetRow(1)
                .withTargetColumn(5)
                .build();

        assertThrows(MovementValidatorException.class,
                () -> moveValidator.validateMove(map, longMove));
    }

    @Test
    @DisplayName("Should throw MovementValidatorException when horizontal vehicle changes row")
    void testHorizontalVehicleCannotChangeRow() {
        MoveVO invalidMove = MoveVO.builder()
                .withVehicle(horizontalCar)
                .withTargetRow(2)
                .withTargetColumn(3)
                .build();

        assertThrows(MovementValidatorException.class,
                () -> moveValidator.validateMove(map, invalidMove));
    }

    @Test
    @DisplayName("Should throw MovementValidatorException when vertical vehicle changes column")
    void testVerticalVehicleCannotChangeColumn() {
        MoveVO invalidMove = MoveVO.builder()
                .withVehicle(verticalCar)
                .withTargetRow(3)
                .withTargetColumn(7)
                .build();

        assertThrows(MovementValidatorException.class,
                () -> moveValidator.validateMove(map, invalidMove));
    }

    @Test
    @DisplayName("Should throw MovementValidatorException when blocked by an obstacle")
    void testMoveBlockedByObstacleThrowsException() {
        VehicleVO blocker = VehicleVO.builder()
                .withHeadHorizontalPosition(4)
                .withHeadVerticalPosition(1)
                .withLength(2)
                .withOrientation(Orientation.VERTICAL)
                .build();

        MapVO blockedMap = MapVO.builder()
                .withNumberOfRows(6)
                .withNumberOfColumns(12)
                .withPlayerExit(ExitVO.builder().withRow(4).withColumn(11).build())
                .withAiExit(ExitVO.builder().withRow(5).withColumn(0).build())
                .withPlayerCar(playerCar)
                .withAiCar(aiCar)
                .withObstacles(List.of(blocker))
                .build();

        MoveVO blockedMove = MoveVO.builder()
                .withVehicle(horizontalCar)
                .withTargetRow(1)
                .withTargetColumn(4)
                .build();

        assertThrows(MovementValidatorException.class,
                () -> moveValidator.validateMove(blockedMap, blockedMove));
    }

    @Test
    @DisplayName("Should throw MovementValidatorException when target position is out of bounds")
    void testOutOfBoundsMoveThrowsException() {
        VehicleVO rightEdgeCar = VehicleVO.builder()
                .withHeadHorizontalPosition(11)
                .withHeadVerticalPosition(1)
                .withLength(2)
                .withOrientation(Orientation.HORIZONTAL)
                .build();

        MoveVO outRight = MoveVO.builder()
                .withVehicle(rightEdgeCar)
                .withTargetRow(1)
                .withTargetColumn(12)
                .build();

        assertThrows(MovementValidatorException.class,
                () -> moveValidator.validateMove(map, outRight));
    }
}