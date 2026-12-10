package hu.nye.progtech.rushhour.ai;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import hu.nye.progtech.rushhour.io.BoardFile;
import hu.nye.progtech.rushhour.model.Board;
import org.junit.jupiter.api.Test;

class RandomMoveStrategyTest {

    @Test
    void alwaysChoosesValidMove() {
        Board board = BoardFile.parse(BoardFile.DEFAULT_BOARD);
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(42));
        for (int i = 0; i < 100; i++) {
            assertTrue(board.isValid(strategy.chooseMove(board)));
        }
    }

    @Test
    void throwsWhenNoMoveExists() {
        Board stuck = BoardFile.parse(List.of("AA", "BB"));
        assertThrows(IllegalStateException.class, () -> new RandomMoveStrategy(new Random(1)).chooseMove(stuck));
    }
}
