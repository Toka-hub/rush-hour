package hu.nye.progtech.rushhour;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Scanner;

import hu.nye.progtech.rushhour.ai.MoveStrategy;
import hu.nye.progtech.rushhour.io.BoardFile;
import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.persistence.HighScoreRepository;
import hu.nye.progtech.rushhour.ui.ConsoleView;
import hu.nye.progtech.rushhour.ui.MoveParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Game {

    static final String COMPUTER_NAME = "Gép";
    private static final Logger LOG = LoggerFactory.getLogger(Game.class);

    private final MoveStrategy computer;
    private final HighScoreRepository scores;
    private final Scanner in;
    private final ConsoleView view;
    private Board board;
    private String playerName;

    public Game(Board board, MoveStrategy computer, HighScoreRepository scores, Scanner in, ConsoleView view) {
        this.board = board;
        this.computer = computer;
        this.scores = scores;
        this.in = in;
        this.view = view;
    }

    public void start() {
        view.showMessage("Üdv a Rush Hour játékban! Add meg a neved:");
        playerName = in.hasNextLine() ? in.nextLine().strip() : "";
        if (playerName.isEmpty()) {
            playerName = "Játékos";
        }
        LOG.info("Játék indul, játékos: {}", playerName);
        view.showHelp();
        view.render(board);
        while (in.hasNextLine()) {
            if (!handle(in.nextLine())) {
                return;
            }
        }
    }

    Board board() {
        return board;
    }

    private boolean handle(String line) {
        String[] parts = line.strip().split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String file = parts.length == 2 ? parts[1] : "";
        if (command.equals("kilep")) {
            view.showMessage("Viszlát!");
            return false;
        } else if (command.equals("sugo")) {
            view.showHelp();
        } else if (command.equals("pontok")) {
            showScores();
        } else if (command.equals("ment") && !file.isEmpty()) {
            save(file);
        } else if (command.equals("betolt") && !file.isEmpty()) {
            load(file);
        } else {
            Move move = MoveParser.parse(line);
            if (move == null) {
                view.showMessage("Ismeretlen parancs. Segítség: sugo");
            } else {
                return playRound(move);
            }
        }
        return true;
    }

    private boolean playRound(Move move) {
        if (!board.isValid(move)) {
            view.showMessage("Szabálytalan lépés.");
            return true;
        }
        board = board.apply(move);
        LOG.info("{} lépett: {}", playerName, move);
        view.render(board);
        if (board.winner().isPresent()) {
            return finish();
        }
        Move computerMove = computer.chooseMove(board);
        board = board.apply(computerMove);
        LOG.info("A gép lépett: {}", computerMove);
        view.showMessage("A gép lépése: " + computerMove.vehicleId() + " " + computerMove.direction().label()
                + " " + computerMove.steps());
        view.render(board);
        return board.winner().isEmpty() || finish();
    }

    private boolean finish() {
        String winner = board.winner().get() == Board.HUMAN_HERO ? playerName : COMPUTER_NAME;
        view.showMessage("Vége a játéknak, a győztes: " + winner);
        LOG.info("Győztes: {}", winner);
        try {
            scores.recordWin(winner);
        } catch (SQLException e) {
            LOG.error("Nem sikerült menteni a győzelmet", e);
            view.showMessage("Nem sikerült menteni a győzelmet.");
        }
        showScores();
        return false;
    }

    private void showScores() {
        try {
            view.showScores(scores.topScores());
        } catch (SQLException e) {
            LOG.error("Nem sikerült lekérni a high score-t", e);
            view.showMessage("Nem sikerült lekérni a high score-t.");
        }
    }

    private void save(String file) {
        try {
            BoardFile.save(Path.of(file), board);
            view.showMessage("Pálya elmentve: " + file);
        } catch (IOException e) {
            LOG.error("Mentési hiba", e);
            view.showMessage("Nem sikerült menteni: " + file);
        }
    }

    private void load(String file) {
        try {
            board = BoardFile.load(Path.of(file));
            view.render(board);
        } catch (IOException | IllegalArgumentException e) {
            LOG.error("Betöltési hiba", e);
            view.showMessage("Nem sikerült betölteni: " + file);
        }
    }
}
