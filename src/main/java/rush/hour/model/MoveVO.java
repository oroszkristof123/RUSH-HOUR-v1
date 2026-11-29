package rush.hour.model;

public final class MoveVO {
    private final VehicleVO vehicle;
    private final int targetRow;
    private final int targetColumn;

    private MoveVO(Builder builder) {
        this.vehicle = builder.vehicle;
        this.targetRow = builder.targetRow;
        this.targetColumn = builder.targetColumn;
    }

    public static Builder builder() {
        return new Builder();
    }

    public VehicleVO getVehicle() {
        return vehicle;
    }

    public int getTargetRow() {
        return targetRow;
    }

    public int getTargetColumn() {
        return targetColumn;
    }

    public static final class Builder {
        private VehicleVO vehicle;
        private int targetRow;
        private int targetColumn;

        public Builder withVehicle(VehicleVO vehicle) {
            this.vehicle = vehicle;
            return this;
        }

        public Builder withTargetRow(int targetRow) {
            this.targetRow = targetRow;
            return this;
        }

        public Builder withTargetColumn(int targetColumn) {
            this.targetColumn = targetColumn;
            return this;
        }

        public MoveVO build() {
            return new MoveVO(this);
        }
    }
}