package rush.hour.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class VehicleVO {
    private final int headHorizontalPosition;
    private final int headVerticalPosition;
    private final int length;
    private final Orientation orientation;
    private final boolean headAtEnd;
    private final char headSymbol;
    private final char bodySymbol;

    private VehicleVO(Builder builder) {
        this.headHorizontalPosition = builder.headHorizontalPosition;
        this.headVerticalPosition = builder.headVerticalPosition;
        this.length = builder.length;
        this.orientation = builder.orientation;
        this.headAtEnd = builder.headAtEnd;
        this.headSymbol = builder.headSymbol;
        this.bodySymbol = builder.bodySymbol;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getHeadHorizontalPosition() {
        return headHorizontalPosition;
    }

    public int getHeadVerticalPosition() {
        return headVerticalPosition;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public boolean isHeadAtEnd() {
        return headAtEnd;
    }

    public char getHeadSymbol() {
        return headSymbol;
    }

    public char getBodySymbol() {
        return bodySymbol;
    }

    public List<int[]> getOccupiedCellsAt(int headRow, int headCol) {
        List<int[]> cells = new ArrayList<>();
        int step = headAtEnd ? -1 : 1;
        for (int i = 0; i < length; i++) {
            int r = orientation == Orientation.VERTICAL ? headRow + (i * step) : headRow;
            int c = orientation == Orientation.HORIZONTAL ? headCol + (i * step) : headCol;
            cells.add(new int[]{r, c});
        }
        return cells;
    }

    public List<int[]> getOccupiedCells() {
        return getOccupiedCellsAt(headVerticalPosition, headHorizontalPosition);
    }

    public VehicleVO withHeadPosition(int newRow, int newCol) {
        return builder()
                .withHeadVerticalPosition(newRow)
                .withHeadHorizontalPosition(newCol)
                .withLength(length)
                .withOrientation(orientation)
                .withHeadAtEnd(headAtEnd)
                .withHeadSymbol(headSymbol)
                .withBodySymbol(bodySymbol)
                .build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        VehicleVO vehicleVO = (VehicleVO) o;
        return headHorizontalPosition == vehicleVO.headHorizontalPosition
                && headVerticalPosition == vehicleVO.headVerticalPosition
                && length == vehicleVO.length
                && headAtEnd == vehicleVO.headAtEnd
                && headSymbol == vehicleVO.headSymbol
                && bodySymbol == vehicleVO.bodySymbol
                && orientation == vehicleVO.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(headHorizontalPosition, headVerticalPosition, length,
                orientation, headAtEnd, headSymbol, bodySymbol);
    }

    public static final class Builder {
        private int headHorizontalPosition;
        private int headVerticalPosition;
        private int length = 2;
        private Orientation orientation = Orientation.HORIZONTAL;
        private boolean headAtEnd = true;
        private char headSymbol = 'V';
        private char bodySymbol = 'v';

        public Builder withHeadHorizontalPosition(int headHorizontalPosition) {
            this.headHorizontalPosition = headHorizontalPosition;
            return this;
        }

        public Builder withHeadVerticalPosition(int headVerticalPosition) {
            this.headVerticalPosition = headVerticalPosition;
            return this;
        }

        public Builder withLength(int length) {
            this.length = length;
            return this;
        }

        public Builder withOrientation(Orientation orientation) {
            this.orientation = orientation;
            return this;
        }

        public Builder withHeadAtEnd(boolean headAtEnd) {
            this.headAtEnd = headAtEnd;
            return this;
        }

        public Builder withHeadSymbol(char headSymbol) {
            this.headSymbol = headSymbol;
            return this;
        }

        public Builder withBodySymbol(char bodySymbol) {
            this.bodySymbol = bodySymbol;
            return this;
        }

        public VehicleVO build() {
            return new VehicleVO(this);
        }
    }
}