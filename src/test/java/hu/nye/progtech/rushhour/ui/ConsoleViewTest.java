package hu.nye.progtech.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import hu.nye.progtech.rushhour.io.BoardFile;
import hu.nye.progtech.rushhour.persistence.Score;
import org.junit.jupiter.api.Test;

class ConsoleViewTest {

    private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    private final ConsoleView view = new ConsoleView(new PrintStream(bytes, true, StandardCharsets.UTF_8));

    private String output() {
        return bytes.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test
    void rendersBoardWithCoordinates() {
        view.render(BoardFile.parse(List.of("AA..", "..BB")));
        assertEquals("   a b c d\n 1 A A . .\n 2 . . B B\n", output());
    }

    @Test
    void showsScores() {
        view.showScores(List.of());
        view.showScores(List.of(new Score("Bálint", 3)));
        assertTrue(output().contains("Még nincs győzelem."));
        assertTrue(output().contains("Bálint: 3"));
    }

    @Test
    void showsHelpAndMessages() {
        view.showHelp();
        view.showMessage("szia");
        assertTrue(output().contains("Parancsok:"));
        assertTrue(output().endsWith("szia\n"));
    }
}
