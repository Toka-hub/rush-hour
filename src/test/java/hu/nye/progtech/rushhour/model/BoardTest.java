package hu.nye.progtech.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class BoardTest {

    private final Vehicle a = new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL);
    private final Vehicle b = new Vehicle('B', new Position(1, 4), 2, Orientation.HORIZONTAL);
    private final Vehicle c = new Vehicle('C', new Position(1, 2), 2, Orientation.VERTICAL);
    private final Board board = new Board(3, 6, List.of(a, b, c));

    @Test
    void validMoveOnFreePath() {
        assertTrue(board.isValid(new Move('A', Direction.RIGHT, 4)));
        assertTrue(board.isValid(new Move('C', Direction.UP, 1)));
    }

    @Test
    void invalidMoves() {
        assertFalse(board.isValid(new Move('A', Direction.RIGHT, 5)), "lecsúszna a tábláról");
        assertFalse(board.isValid(new Move('A', Direction.LEFT, 1)), "tábla széle");
        assertFalse(board.isValid(new Move('A', Direction.DOWN, 1)), "rossz irány");
        assertFalse(board.isValid(new Move('A', Direction.RIGHT, 0)), "nulla lépés");
        assertFalse(board.isValid(new Move('B', Direction.LEFT, 2)), "C útban van");
        assertFalse(board.isValid(new Move('X', Direction.LEFT, 1)), "nincs ilyen jármű");
    }

    @Test
    void applyReturnsNewBoardAndKeepsOriginal() {
        Board moved = board.apply(new Move('A', Direction.RIGHT, 2));
        assertEquals(new Position(0, 2), moved.vehicle('A').get().start());
        assertEquals(new Position(0, 0), board.vehicle('A').get().start());
    }

    @Test
    void applyRejectsInvalidMove() {
        assertThrows(IllegalArgumentException.class, () -> board.apply(new Move('B', Direction.LEFT, 2)));
    }

    @Test
    void possibleMoves() {
        assertEquals(List.of(new Move('C', Direction.UP, 1)), board.possibleMoves('C'));
        assertEquals(4, board.possibleMoves('A').size());
        assertEquals(List.of(new Move('B', Direction.LEFT, 1)), board.possibleMoves('B'));
    }

    @Test
    void winner() {
        assertEquals(Optional.empty(), board.winner());
        assertEquals(Optional.of('A'), board.apply(new Move('A', Direction.RIGHT, 4)).winner());
        Board bWins = new Board(3, 6, List.of(a, new Vehicle('B', new Position(2, 0), 2, Orientation.HORIZONTAL)));
        assertEquals(Optional.of('B'), bWins.winner());
    }

    @Test
    void vehicleAtAndIsFree() {
        assertEquals(Optional.of(c), board.vehicleAt(new Position(2, 2)));
        assertTrue(board.isFree(new Position(2, 0)));
        assertFalse(board.isFree(new Position(0, 1)));
        assertFalse(board.isFree(new Position(3, 0)));
    }

    @Test
    void constructorRejectsBadLayouts() {
        Vehicle outside = new Vehicle('D', new Position(2, 5), 2, Orientation.HORIZONTAL);
        Vehicle overlapping = new Vehicle('D', new Position(0, 1), 2, Orientation.VERTICAL);
        Vehicle duplicate = new Vehicle('A', new Position(2, 4), 1, Orientation.HORIZONTAL);
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 6, List.of(a, outside)));
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 6, List.of(a, overlapping)));
        assertThrows(IllegalArgumentException.class, () -> new Board(3, 6, List.of(a, duplicate)));
    }
}
