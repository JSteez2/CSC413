package edu.sfsu.csc413.chess.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;

import java.util.List;
import java.util.Random;

/** The simplest computer player: any legal move, picked at random. */
public class RandomPlayer implements ComputerPlayer {

    private final Random moveRoller;

    /** A random player that plays differently every game. */
    public RandomPlayer() {
        this(new Random());
    }

    /** A random player with a given Random, so a test gets the same games every run. */
    public RandomPlayer(Random moveRollerToUse) {
        this.moveRoller = moveRollerToUse;
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> movesAvailable = game.legalMoves();
        if (movesAvailable.isEmpty()) {
            throw new IllegalStateException("No legal moves: the game is already over.");
        }
        int pickedIndex = moveRoller.nextInt(movesAvailable.size());
        return movesAvailable.get(pickedIndex);
    }
}
