package hu.nye.progtech.rushhour.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BoardFileTest {

    @Test
    void parseDefaultBoard() {
        Board board = BoardFile.parse(BoardFile.DEFAULT_BOARD);
        assertEquals(6, board.rows());
        assertEquals(12, board.cols());
        assertEquals(9, board.vehicles().size());
        assertEquals(new Vehicle('C', new Position(1, 5), 3, Orientation.VERTICAL), board.vehicle('C').get());
        assertEquals(new Vehicle('A', new Position(2, 2), 2, Orientation.HORIZONTAL), board.vehicle('A').get());
    }

    @Test
    void formatIsInverseOfParse() {
        assertEquals(BoardFile.DEFAULT_BOARD, BoardFile.format(BoardFile.parse(BoardFile.DEFAULT_BOARD)));
    }

    @Test
    void saveAndLoad(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("palya.txt");
        Board board = BoardFile.parse(BoardFile.DEFAULT_BOARD);
        BoardFile.save(file, board);
        assertEquals(board, BoardFile.load(file));
    }

    @Test
    void rejectsInvalidBoards() {
        assertThrows(IllegalArgumentException.class, () -> BoardFile.parse(List.of()));
        assertThrows(IllegalArgumentException.class, () -> BoardFile.parse(List.of("AA..", "BB.")));
        assertThrows(IllegalArgumentException.class, () -> BoardFile.parse(List.of("AA.#", "..BB")));
        assertThrows(IllegalArgumentException.class, () -> BoardFile.parse(List.of("AA..", "....")));
        assertThrows(IllegalArgumentException.class, () -> BoardFile.parse(List.of("AA.C", "C.BB")));
        assertThrows(IllegalArgumentException.class, () -> BoardFile.parse(List.of("AA.C", "BB..", "...C")));
    }
}
