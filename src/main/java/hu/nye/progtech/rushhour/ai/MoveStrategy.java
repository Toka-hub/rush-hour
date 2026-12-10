package hu.nye.progtech.rushhour.ai;

import hu.nye.progtech.rushhour.model.Board;
import hu.nye.progtech.rushhour.model.Move;

public interface MoveStrategy {

    Move chooseMove(Board board);
}
