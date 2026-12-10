package hu.nye.progtech.rushhour.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class HighScoreRepository {

    private static final String UPDATE_SQL = "UPDATE high_score SET wins = wins + 1 WHERE name = ?";
    private static final String INSERT_SQL = "INSERT INTO high_score (name, wins) VALUES (?, 1)";

    private final String jdbcUrl;

    public HighScoreRepository(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public void init() throws SQLException {
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS high_score (name VARCHAR(50) PRIMARY KEY, wins INT NOT NULL)");
        }
    }

    public void recordWin(String name) throws SQLException {
        try (Connection c = connect(); PreparedStatement update = c.prepareStatement(UPDATE_SQL)) {
            update.setString(1, name);
            if (update.executeUpdate() == 0) {
                try (PreparedStatement insert = c.prepareStatement(INSERT_SQL)) {
                    insert.setString(1, name);
                    insert.executeUpdate();
                }
            }
        }
    }

    public List<Score> topScores() throws SQLException {
        List<Score> scores = new ArrayList<>();
        try (Connection c = connect(); Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT name, wins FROM high_score ORDER BY wins DESC, name")) {
            while (rs.next()) {
                scores.add(new Score(rs.getString("name"), rs.getInt("wins")));
            }
        }
        return scores;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }
}
