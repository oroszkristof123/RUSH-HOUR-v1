package rush.hour.service.map;

import java.util.ArrayList;
import java.util.List;
import rush.hour.model.ExitVO;
import rush.hour.model.MapVO;
import rush.hour.model.Orientation;
import rush.hour.model.VehicleVO;
import rush.hour.service.exception.MapParserException;

public class MapParser {
    private final int numberOfRows;
    private final int numberOfColumns;
    private final int wallSize;

    public MapParser(int numberOfRows, int numberOfColumns, int wallSize) {
        this.numberOfRows = numberOfRows;
        this.numberOfColumns = numberOfColumns;
        this.wallSize = wallSize;
    }

    public MapVO parseMap(List<String> rawMap) throws MapParserException {
        int expectedRows = numberOfRows + wallSize;
        int expectedCols = numberOfColumns + wallSize;

        if (rawMap == null || rawMap.size() != expectedRows) {
            throw new MapParserException("Invalid number of rows in map file.");
        }
        for (String line : rawMap) {
            if (line.length() != expectedCols) {
                throw new MapParserException("Invalid row length in map file.");
            }
        }

        ExitVO playerExit = null;
        ExitVO aiExit = null;
        VehicleVO playerCar = null;
        VehicleVO aiCar = null;
        List<VehicleVO> obstacles = new ArrayList<>();

        for (int r = 1; r <= numberOfRows; r++) {
            String rowStr = rawMap.get(r);
            if (rowStr.charAt(0) == '<') {
                aiExit = ExitVO.builder().withRow(r - 1).withColumn(0).build();
            }
            if (rowStr.charAt(expectedCols - 1) == '>') {
                playerExit = ExitVO.builder().withRow(r - 1).withColumn(numberOfColumns - 1).build();
            }
        }

        for (int r = 1; r <= numberOfRows; r++) {
            for (int c = 1; c <= numberOfColumns; c++) {
                char ch = rawMap.get(r).charAt(c);
                int boardR = r - 1;
                int boardC = c - 1;

                if (ch == 'P') {
                    playerCar = parseHorizontalVehicle(rawMap, r, c, boardR, boardC, 'P', 'p');
                } else if (ch == 'E') {
                    aiCar = parseHorizontalVehicle(rawMap, r, c, boardR, boardC, 'E', 'e');
                } else if (ch == 'V') {
                    obstacles.add(parseHorizontalVehicle(rawMap, r, c, boardR, boardC, 'V', 'v'));
                } else if (ch == 'H') {
                    obstacles.add(parseVerticalVehicle(rawMap, r, c, boardR, boardC, 'H', 'h'));
                }
            }
        }

        if (playerCar == null || aiCar == null || playerExit == null || aiExit == null) {
            throw new MapParserException("Map must contain player car, AI car, and both exits.");
        }

        return MapVO.builder()
                .withNumberOfRows(numberOfRows)
                .withNumberOfColumns(numberOfColumns)
                .withPlayerExit(playerExit)
                .withAiExit(aiExit)
                .withPlayerCar(playerCar)
                .withAiCar(aiCar)
                .withObstacles(obstacles)
                .build();
    }

    private VehicleVO parseHorizontalVehicle(
            List<String> rawMap, int r, int c, int boardR, int boardC,
            char headChar, char bodyChar) throws MapParserException {
        int leftCount = 0;
        while (c - 1 - leftCount >= 1 && rawMap.get(r).charAt(c - 1 - leftCount) == bodyChar) {
            leftCount++;
        }
        int rightCount = 0;
        while (c + 1 + rightCount <= numberOfColumns
                && rawMap.get(r).charAt(c + 1 + rightCount) == bodyChar) {
            rightCount++;
        }

        if (leftCount > 0 && rightCount > 0) {
            throw new MapParserException("Invalid horizontal vehicle layout.");
        }
        int length = 1 + Math.max(leftCount, rightCount);
        if (length < 2) {
            throw new MapParserException("Vehicle length must be at least 2.");
        }
        boolean headAtEnd = leftCount > 0;

        return VehicleVO.builder()
                .withHeadVerticalPosition(boardR)
                .withHeadHorizontalPosition(boardC)
                .withLength(length)
                .withOrientation(Orientation.HORIZONTAL)
                .withHeadAtEnd(headAtEnd)
                .withHeadSymbol(headChar)
                .withBodySymbol(bodyChar)
                .build();
    }

    private VehicleVO parseVerticalVehicle(
            List<String> rawMap, int r, int c, int boardR, int boardC,
            char headChar, char bodyChar) throws MapParserException {
        int upCount = 0;
        while (r - 1 - upCount >= 1 && rawMap.get(r - 1 - upCount).charAt(c) == bodyChar) {
            upCount++;
        }
        int downCount = 0;
        while (r + 1 + downCount <= numberOfRows
                && rawMap.get(r + 1 + downCount).charAt(c) == bodyChar) {
            downCount++;
        }

        if (upCount > 0 && downCount > 0) {
            throw new MapParserException("Invalid vertical vehicle layout.");
        }
        int length = 1 + Math.max(upCount, downCount);
        if (length < 2) {
            throw new MapParserException("Vehicle length must be at least 2.");
        }
        boolean headAtEnd = upCount > 0;

        return VehicleVO.builder()
                .withHeadVerticalPosition(boardR)
                .withHeadHorizontalPosition(boardC)
                .withLength(length)
                .withOrientation(Orientation.VERTICAL)
                .withHeadAtEnd(headAtEnd)
                .withHeadSymbol(headChar)
                .withBodySymbol(bodyChar)
                .build();
    }
}