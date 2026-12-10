package hu.nye.progtech.rushhour.model;

public enum Direction {
    UP(-1, 0, Orientation.VERTICAL, "fel"),
    DOWN(1, 0, Orientation.VERTICAL, "le"),
    LEFT(0, -1, Orientation.HORIZONTAL, "balra"),
    RIGHT(0, 1, Orientation.HORIZONTAL, "jobbra");

    private final int rowDelta;
    private final int colDelta;
    private final Orientation orientation;
    private final String label;

    Direction(int rowDelta, int colDelta, Orientation orientation, String label) {
        this.rowDelta = rowDelta;
        this.colDelta = colDelta;
        this.orientation = orientation;
        this.label = label;
    }

    public int rowDelta() {
        return rowDelta;
    }

    public int colDelta() {
        return colDelta;
    }

    public Orientation orientation() {
        return orientation;
    }

    public String label() {
        return label;
    }
}
