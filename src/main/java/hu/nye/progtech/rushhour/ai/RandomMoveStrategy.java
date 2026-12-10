package hu.nye.progtech.rushhour.ai;

import java.util.List;
import java.util.Random;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;
import hu.nye.progtech.rushhour.model.Vehicle;

public class RandomMoveStrategy implements MoveStrategy {

    private final Random random;

    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Move chooseMove(Board board) {
        List<Vehicle> vehicles = board.vehicles();
        if (vehicles.stream().allMatch(v -> board.possibleMoves(v.id()).isEmpty())) {
            throw new IllegalStateException("Egyik járműnek sincs lehetséges lépése.");
        }
        while (true) {
            Vehicle vehicle = vehicles.get(random.nextInt(vehicles.size()));
            List<Move> moves = board.possibleMoves(vehicle.id());
            if (!moves.isEmpty()) {
                return moves.get(random.nextInt(moves.size()));
            }
        }
    }
}
