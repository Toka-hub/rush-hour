package hu.nye.progtech.rushhour.ui;

import java.io.PrintStream;
import java.util.List;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;
import hu.nye.progtech.rushhour.persistence.Score;

public class ConsoleView {

    private final PrintStream out;

    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    public void render(Board board) {
        StringBuilder header = new StringBuilder("   ");
        for (int c = 0; c < board.cols(); c++) {
            header.append((char) ('a' + c)).append(' ');
        }
        out.println(header.toString().stripTrailing());
        for (int r = 0; r < board.rows(); r++) {
            StringBuilder line = new StringBuilder(String.format("%2d ", r + 1));
            for (int c = 0; c < board.cols(); c++) {
                line.append(board.vehicleAt(new Position(r, c)).map(Vehicle::id).orElse('.')).append(' ');
            }
            out.println(line.toString().stripTrailing());
        }
    }

    public void showScores(List<Score> scores) {
        out.println("--- High score ---");
        if (scores.isEmpty()) {
            out.println("Még nincs győzelem.");
        }
        for (Score s : scores) {
            out.println(s.name() + ": " + s.wins());
        }
    }

    public void showHelp() {
        out.println("Lépés: <jármű> <irány> <mezők>, pl. A j 2 (irány: j=jobbra, b=balra, f=fel, l=le)");
        out.println("A te autód az A, a jobb szélre kell kijutnia. A gépé a B, neki a bal szélre.");
        out.println("Parancsok: ment <fájl>, betolt <fájl>, pontok, sugo, kilep");
    }

    public void showMessage(String message) {
        out.println(message);
    }
}
