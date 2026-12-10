package hu.nye.progtech.rushhour.ui;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;

public final class MoveParser {

    private MoveParser() {
    }

    public static Move parse(String input) {
        String[] parts = input.strip().split("\\s+");
        if (parts.length != 3 || parts[0].length() != 1 || !Character.isLetter(parts[0].charAt(0))) {
            return null;
        }
        if (!parts[2].matches("\\d+")) {
            return null;
        }
        Direction direction = switch (parts[1].toLowerCase()) {
            case "j" -> Direction.RIGHT;
            case "b" -> Direction.LEFT;
            case "f" -> Direction.UP;
            case "l" -> Direction.DOWN;
            default -> null;
        };
        if (direction == null) {
            return null;
        }
        return new Move(Character.toUpperCase(parts[0].charAt(0)), direction, Integer.parseInt(parts[2]));
    }
}
