package hu.nye.progtech.rushhour.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HighScoreRepositoryTest {

    private HighScoreRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        repository = new HighScoreRepository("jdbc:h2:mem:test" + System.nanoTime() + ";DB_CLOSE_DELAY=-1");
        repository.init();
    }

    @Test
    void emptyAtStart() throws SQLException {
        assertEquals(List.of(), repository.topScores());
    }

    @Test
    void countsWinsAndSortsDescending() throws SQLException {
        repository.recordWin("Anna");
        repository.recordWin("Bálint");
        repository.recordWin("Bálint");
        assertEquals(List.of(new Score("Bálint", 2), new Score("Anna", 1)), repository.topScores());
    }

    @Test
    void initCanRunTwice() throws SQLException {
        repository.recordWin("Anna");
        repository.init();
        assertEquals(List.of(new Score("Anna", 1)), repository.topScores());
    }
}
