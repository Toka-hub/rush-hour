package hu.nye.progtech.rushhour.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class VehicleTest {

    @Test
    void cellsOfVerticalVehicle() {
        Vehicle v = new Vehicle('C', new Position(1, 2), 3, Orientation.VERTICAL);
        assertEquals(List.of(new Position(1, 2), new Position(2, 2), new Position(3, 2)), v.cells());
        assertEquals(new Position(3, 2), v.end());
    }

    @Test
    void movedCreatesNewVehicle() {
        Vehicle v = new Vehicle('A', new Position(0, 0), 2, Orientation.HORIZONTAL);
        assertEquals(new Position(0, 3), v.moved(Direction.RIGHT, 3).start());
        assertEquals(new Position(0, 0), v.start());
    }

    @Test
    void lengthMustBePositive() {
        assertThrows(IllegalArgumentException.class,
                () -> new Vehicle('A', new Position(0, 0), 0, Orientation.HORIZONTAL));
    }
}
