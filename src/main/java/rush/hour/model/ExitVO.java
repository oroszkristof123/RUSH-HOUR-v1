package rush.hour.model;

import java.util.Objects;

public final class ExitVO {
    private final int row;
    private final int column;

    private ExitVO(Builder builder) {
        this.row = builder.row;
        this.column = builder.column;
    }

    public static Builder builder() {
        return new Builder();
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ExitVO exitVO = (ExitVO) o;
        return row == exitVO.row && column == exitVO.column;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, column);
    }

    public static final class Builder {
        private int row;
        private int column;

        public Builder withRow(int row) {
            this.row = row;
            return this;
        }

        public Builder withColumn(int column) {
            this.column = column;
            return this;
        }

        public ExitVO build() {
            return new ExitVO(this);
        }
    }
}