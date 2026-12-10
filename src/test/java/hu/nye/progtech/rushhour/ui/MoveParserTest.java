package hu.nye.progtech.rushhour.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import hu.nye.progtech.rushhour.model.Direction;
import hu.nye.progtech.rushhour.model.Move;
import org.junit.jupiter.api.Test;

class MoveParserTest {

    @Test
    void parsesMoves() {
        assertEquals(new Move('A', Direction.RIGHT, 2), MoveParser.parse("A j 2"));
        assertEquals(new Move('C', Direction.UP, 1), MoveParser.parse(" c F 1 "));
        assertEquals(new Move('D', Direction.DOWN, 3), MoveParser.parse("D l 3"));
        assertEquals(new Move('B', Direction.LEFT, 1), MoveParser.parse("B b 1"));
    }

    @Test
    void rejectsInvalidInput() {
        assertNull(MoveParser.parse(""));
        assertNull(MoveParser.parse("A x 2"));
        assertNull(MoveParser.parse("A j ketto"));
        assertNull(MoveParser.parse("AB j 2"));
        assertNull(MoveParser.parse("1 j 2"));
    }
}
