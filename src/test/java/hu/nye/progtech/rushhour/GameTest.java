package hu.nye.progtech.rushhour;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

import hu.nye.progtech.rushhour.ai.MoveStrategy;
import hu.nye.progtech.rushhour.io.BoardFile;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameTest {

    private final Board board = BoardFile.parse(List.of("AA...", "...BB", "....."));
    private final MoveStrategy computer = mock(MoveStrategy.class);
    private final HighScoreRepository scores = mock(HighScoreRepository.class);
    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();

    private Game game(String input) {
        ConsoleView view = new ConsoleView(new PrintStream(bytes, true, StandardCharsets.UTF_8));
        return new Game(board, computer, scores, new Scanner(input), view);
    }

    private String output() {
        return bytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void humanWins() throws SQLException {
        game("Bálint\nA j 3\n").start();
        verify(scores).recordWin("Bálint");
        verify(computer, never()).chooseMove(any());
        assertTrue(output().contains("a győztes: Bálint"));
    }

    @Test
    void computerWins() throws SQLException {
        when(computer.chooseMove(any())).thenReturn(new Move('B', Direction.LEFT, 3));
        game("Bálint\nA j 1\n").start();
        verify(scores).recordWin(Game.COMPUTER_NAME);
    }

    @Test
    void gameContinuesUntilQuit() throws SQLException {
        when(computer.chooseMove(any())).thenReturn(new Move('B', Direction.LEFT, 1));
        Game game = game("\nA j 1\nkilep\nA j 1\n");
        game.start();
        assertEquals(1, game.board().vehicle('A').get().start().col());
        assertTrue(output().contains("Viszlát!"));
        verify(scores, never()).recordWin(any());
    }

    @Test
    void rejectsUnknownCommandAndIllegalMove() {
        game("Bálint\nvalami\nA b 1\nsugo\n").start();
        assertTrue(output().contains("Ismeretlen parancs."));
        assertTrue(output().contains("Szabálytalan lépés."));
    }

    @Test
    void showsScoresAndHandlesDatabaseErrors() throws SQLException {
        doThrow(new SQLException("hiba")).when(scores).recordWin(any());
        when(scores.topScores()).thenThrow(new SQLException("hiba"));
        game("Bálint\npontok\nA j 3\n").start();
        assertTrue(output().contains("Nem sikerült lekérni a high score-t."));
        assertTrue(output().contains("Nem sikerült menteni a győzelmet."));
    }

    @Test
    void savesAndLoadsBoard(@TempDir Path dir) {
        Path file = dir.resolve("mentes.txt");
        Game game = game("Bálint\nment " + file + "\nbetolt " + file + "\nbetolt " + dir.resolve("nincs.txt") + "\n");
        game.start();
        assertEquals(board, game.board());
        assertTrue(output().contains("Pálya elmentve"));
        assertTrue(output().contains("Nem sikerült betölteni"));
    }

    @Test
    void saveErrorIsReported(@TempDir Path dir) {
        game("Bálint\nment " + dir + "\n").start();
        assertTrue(output().contains("Nem sikerült menteni"));
    }
}
