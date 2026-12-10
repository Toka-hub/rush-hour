package hu.nye.progtech.rushhour.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public record Board(int rows, int cols, List<Vehicle> vehicles) {

    public static final char HUMAN_HERO = 'A';
    public static final char COMPUTER_HERO = 'B';

    public Board {
        vehicles = List.copyOf(vehicles);
        Set<Position> used = new HashSet<>();
        Set<Character> ids = new HashSet<>();
        for (Vehicle v : vehicles) {
            if (!ids.add(v.id())) {
                throw new IllegalArgumentException("Kétszer szereplő jármű: " + v.id());
            }
            for (Position p : v.cells()) {
                if (!isInside(p, rows, cols) || !used.add(p)) {
                    throw new IllegalArgumentException("Hibás járműelhelyezés: " + v.id());
                }
            }
        }
    }

    public Optional<Vehicle> vehicle(char id) {
        return vehicles.stream().filter(v -> v.id() == id).findFirst();
    }

    public Optional<Vehicle> vehicleAt(Position position) {
        return vehicles.stream().filter(v -> v.cells().contains(position)).findFirst();
    }

    public boolean isFree(Position position) {
        return isInside(position, rows, cols) && vehicleAt(position).isEmpty();
    }

    public boolean isValid(Move move) {
        Optional<Vehicle> found = vehicle(move.vehicleId());
        if (found.isEmpty() || move.steps() < 1 || move.direction().orientation() != found.get().orientation()) {
            return false;
        }
        Vehicle v = found.get();
        boolean forward = move.direction() == Direction.RIGHT || move.direction() == Direction.DOWN;
        Position front = forward ? v.end() : v.start();
        for (int i = 1; i <= move.steps(); i++) {
            if (!isFree(front.move(move.direction(), i))) {
                return false;
            }
        }
        return true;
    }

    public Board apply(Move move) {
        if (!isValid(move)) {
            throw new IllegalArgumentException("Szabálytalan lépés: " + move);
        }
        List<Vehicle> moved = new ArrayList<>();
        for (Vehicle v : vehicles) {
            moved.add(v.id() == move.vehicleId() ? v.moved(move.direction(), move.steps()) : v);
        }
        return new Board(rows, cols, moved);
    }

    public List<Move> possibleMoves(char vehicleId) {
        List<Move> moves = new ArrayList<>();
        for (Direction d : Direction.values()) {
            for (int steps = 1; isValid(new Move(vehicleId, d, steps)); steps++) {
                moves.add(new Move(vehicleId, d, steps));
            }
        }
        return moves;
    }

    public Optional<Character> winner() {
        if (vehicle(HUMAN_HERO).map(v -> v.end().col() == cols - 1).orElse(false)) {
            return Optional.of(HUMAN_HERO);
        }
        if (vehicle(COMPUTER_HERO).map(v -> v.start().col() == 0).orElse(false)) {
            return Optional.of(COMPUTER_HERO);
        }
        return Optional.empty();
    }

    private static boolean isInside(Position p, int rows, int cols) {
        return p.row() >= 0 && p.row() < rows && p.col() >= 0 && p.col() < cols;
    }
}
