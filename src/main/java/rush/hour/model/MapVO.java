package rush.hour.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MapVO {
    private final int numberOfRows;
    private final int numberOfColumns;
    private final ExitVO playerExit;
    private final ExitVO aiExit;
    private VehicleVO playerCar;
    private VehicleVO aiCar;
    private final List<VehicleVO> obstacles;

    private MapVO(Builder builder) {
        this.numberOfRows = builder.numberOfRows;
        this.numberOfColumns = builder.numberOfColumns;
        this.playerExit = builder.playerExit;
        this.aiExit = builder.aiExit;
        this.playerCar = builder.playerCar;
        this.aiCar = builder.aiCar;
        this.obstacles = new ArrayList<>(builder.obstacles);
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getNumberOfRows() {
        return numberOfRows;
    }

    public int getNumberOfColumns() {
        return numberOfColumns;
    }

    public ExitVO getPlayerExit() {
        return playerExit;
    }

    public ExitVO getAiExit() {
        return aiExit;
    }

    public VehicleVO getPlayerCar() {
        return playerCar;
    }

    public VehicleVO getAiCar() {
        return aiCar;
    }

    public List<VehicleVO> getObstacles() {
        return Collections.unmodifiableList(obstacles);
    }

    public List<VehicleVO> getAllVehicles() {
        List<VehicleVO> all = new ArrayList<>();
        if (playerCar != null) {
            all.add(playerCar);
        }
        if (aiCar != null) {
            all.add(aiCar);
        }
        all.addAll(obstacles);
        return all;
    }

    public VehicleVO findVehicleByHead(int row, int col) {
        for (VehicleVO vehicle : getAllVehicles()) {
            if (vehicle.getHeadVerticalPosition() == row
                    && vehicle.getHeadHorizontalPosition() == col) {
                return vehicle;
            }
        }
        return null;
    }

    public void updateVehicle(VehicleVO oldVehicle, VehicleVO newVehicle) {
        if (oldVehicle.equals(playerCar)) {
            playerCar = newVehicle;
            return;
        }
        if (oldVehicle.equals(aiCar)) {
            aiCar = newVehicle;
            return;
        }
        int idx = obstacles.indexOf(oldVehicle);
        if (idx != -1) {
            obstacles.set(idx, newVehicle);
        }
    }

    public static final class Builder {
        private int numberOfRows;
        private int numberOfColumns;
        private ExitVO playerExit;
        private ExitVO aiExit;
        private VehicleVO playerCar;
        private VehicleVO aiCar;
        private List<VehicleVO> obstacles = new ArrayList<>();

        public Builder withNumberOfRows(int numberOfRows) {
            this.numberOfRows = numberOfRows;
            return this;
        }

        public Builder withNumberOfColumns(int numberOfColumns) {
            this.numberOfColumns = numberOfColumns;
            return this;
        }

        public Builder withPlayerExit(ExitVO playerExit) {
            this.playerExit = playerExit;
            return this;
        }

        public Builder withAiExit(ExitVO aiExit) {
            this.aiExit = aiExit;
            return this;
        }

        public Builder withPlayerCar(VehicleVO playerCar) {
            this.playerCar = playerCar;
            return this;
        }

        public Builder withAiCar(VehicleVO aiCar) {
            this.aiCar = aiCar;
            return this;
        }

        public Builder withObstacles(List<VehicleVO> obstacles) {
            this.obstacles = new ArrayList<>(obstacles);
            return this;
        }

        public MapVO build() {
            return new MapVO(this);
        }
    }
}