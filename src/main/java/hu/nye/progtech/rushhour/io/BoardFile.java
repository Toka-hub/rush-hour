package hu.nye.progtech.rushhour.io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Orientation;
import hu.nye.progtech.rushhour.model.Position;
import hu.nye.progtech.rushhour.model.Vehicle;

public final class BoardFile {

    public static final List<String> DEFAULT_BOARD = List.of(
            "EEE......F..",
            ".....C...FI.",
            "..AA.CD...I.",
            ".G...CD.BB..",
            ".G....D.....",
            ".G....HHH...");

    private BoardFile() {
    }

    public static Board load(Path path) throws IOException {
        return parse(Files.readAllLines(path, StandardCharsets.UTF_8));
    }

    public static void save(Path path, Board board) throws IOException {
        Files.write(path, format(board), StandardCharsets.UTF_8);
    }

    public static Board parse(List<String> lines) {
        List<String> rows = lines.stream().map(String::strip).filter(s -> !s.isEmpty()).toList();
        if (rows.isEmpty() || rows.stream().anyMatch(r -> r.length() != rows.get(0).length())) {
            throw new IllegalArgumentException("A pálya sorai üresek vagy nem egyforma hosszúak.");
        }
        Map<Character, List<Position>> cells = new TreeMap<>();
        for (int r = 0; r < rows.size(); r++) {
            for (int c = 0; c < rows.get(r).length(); c++) {
                char ch = rows.get(r).charAt(c);
                if (Character.isLetter(ch)) {
                    cells.computeIfAbsent(ch, k -> new ArrayList<>()).add(new Position(r, c));
                } else if (ch != '.') {
                    throw new IllegalArgumentException("Ismeretlen karakter a pályán: " + ch);
                }
            }
        }
        List<Vehicle> vehicles = new ArrayList<>();
        cells.forEach((id, list) -> vehicles.add(toVehicle(id, list)));
        Board board = new Board(rows.size(), rows.get(0).length(), vehicles);
        if (board.vehicle(Board.HUMAN_HERO).isEmpty() || board.vehicle(Board.COMPUTER_HERO).isEmpty()) {
            throw new IllegalArgumentException("A pályán kell lennie A és B céljárműnek.");
        }
        return board;
    }

    public static List<String> format(Board board) {
        List<String> lines = new ArrayList<>();
        for (int r = 0; r < board.rows(); r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < board.cols(); c++) {
                sb.append(board.vehicleAt(new Position(r, c)).map(Vehicle::id).orElse('.'));
            }
            lines.add(sb.toString());
        }
        return lines;
    }

    private static Vehicle toVehicle(char id, List<Position> list) {
        Position first = list.get(0);
        Position last = list.get(list.size() - 1);
        boolean horizontal = first.row() == last.row();
        int span = horizontal ? last.col() - first.col() + 1 : last.row() - first.row() + 1;
        if (span != list.size() || (!horizontal && first.col() != last.col())) {
            throw new IllegalArgumentException("A jármű nem egyenes vonalú: " + id);
        }
        return new Vehicle(id, first, list.size(), horizontal ? Orientation.HORIZONTAL : Orientation.VERTICAL);
    }
}
