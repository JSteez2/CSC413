package edu.sfsu.csc413.chess.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;

/** Anything that can pick a move for the side whose turn it is. */
public interface ComputerPlayer {

    /** A legal move for game.sideToMove(); leaves the game unchanged. */
    Move chooseMove(Game game);
}
