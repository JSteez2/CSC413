package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Move;

import java.util.ArrayList;
import java.util.List;

/**
 * Perft ("performance test"): counts every sequence of legal moves of an
 * exact length, to compare with counts other engines agree on.
 *
 * <p>It is backtracking: choose a move (play it), explore (count from
 * there), unchoose (undo it). Because every move is undone, the game ends
 * exactly as it started.
 */
public final class Perft {

    private Perft() {
    }

    /**
     * The number of sequences of exactly {@code depth} legal moves from the
     * game's current position. A move by either side counts as one. Leaves
     * the game as it found it.
     */
    public static long count(Game game, int depth) {
        if (depth == 0) {
            return 1;
        }
        List<Move> movesToTry = new ArrayList<>(game.legalMoves());
        long sequenceCount = 0;
        for (Move triedMove : movesToTry) {
            game.play(triedMove);
            sequenceCount = sequenceCount + count(game, depth - 1);
            game.undoLastMove();
        }
        return sequenceCount;
    }
}
