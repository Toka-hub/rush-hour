package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.List;

public record Vehicle(char id, Position start, int length, Orientation orientation) {

    public Vehicle {
        if (length < 1) {
            throw new IllegalArgumentException("A jármű hossza legalább 1: " + length);
        }
    }

    public List<Position> cells() {
        Direction step = orientation == Orientation.HORIZONTAL ? Direction.RIGHT : Direction.DOWN;
        List<Position> cells = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            cells.add(start.move(step, i));
        }
        return cells;
    }

    public Position end() {
        return cells().get(length - 1);
    }

    public Vehicle moved(Direction direction, int steps) {
        return new Vehicle(id, start.move(direction, steps), length, orientation);
    }
}
