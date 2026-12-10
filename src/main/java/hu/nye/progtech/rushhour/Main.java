package hu.nye.progtech.rushhour;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Random;
import java.util.Scanner;

import hu.nye.progtech.rushhour.ai.RandomMoveStrategy;
import hu.nye.progtech.rushhour.io.BoardFile;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleView;

public final class Main {

    private static final Path BOARD_FILE = Path.of("palya.txt");

    private Main() {
    }

    public static void main(String[] args) throws SQLException {
        ConsoleView view = new ConsoleView(System.out);
        HighScoreRepository scores = new HighScoreRepository("jdbc:h2:./rushhour");
        scores.init();
        Board board = loadBoard(view);
        Charset charset = System.console() != null ? System.console().charset() : Charset.defaultCharset();
        Scanner in = new Scanner(System.in, charset);
        new Game(board, new RandomMoveStrategy(new Random()), scores, in, view).start();
    }

    private static Board loadBoard(ConsoleView view) {
        if (Files.exists(BOARD_FILE)) {
            try {
                return BoardFile.load(BOARD_FILE);
            } catch (IOException | IllegalArgumentException e) {
                view.showMessage("Hibás pályafájl, az alapértelmezett pálya töltődik be.");
            }
        }
        return BoardFile.parse(BoardFile.DEFAULT_BOARD);
    }
}
