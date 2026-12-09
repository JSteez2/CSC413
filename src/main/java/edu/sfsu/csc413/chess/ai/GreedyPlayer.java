package edu.sfsu.csc413.chess.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.engine.GameStatus;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A computer player that looks one move ahead.
 *
 * <p>It picks, in this order:
 * <ol>
 *   <li>a move that checkmates right away, if there is one;</li>
 *   <li>otherwise the capture that wins the most valuable piece;</li>
 *   <li>otherwise any legal move, at random.</li>
 * </ol>
 *
 * <p>It tries each move on the real game and undoes it straight away, so the
 * game is exactly as it was when this returns.
 */
public class GreedyPlayer implements ComputerPlayer {

    private final Random randomPicker;

    /** A greedy player whose random choices are different every game. */
    public GreedyPlayer() {
        this(new Random());
    }

    /** A greedy player with a given Random, so a test can get the same choices every run. */
    public GreedyPlayer(Random randomPickerToUse) {
        this.randomPicker = randomPickerToUse;
    }

    @Override
    public Move chooseMove(Game game) {
        List<Move> movesToConsider = new ArrayList<>(game.legalMoves());
        if (movesToConsider.isEmpty()) {
            throw new IllegalStateException("No legal moves: the game is already over.");
        }

        // 1. Mate in one: try each move, and keep it if the other side is checkmated.
        for (Move candidateMove : movesToConsider) {
            game.play(candidateMove);
            boolean deliversMate = game.status() == GameStatus.CHECKMATE;
            game.undoLastMove();
            if (deliversMate) {
                return candidateMove;
            }
        }

        // 2. Best capture: the move that takes the most valuable piece.
        Move bestCaptureSoFar = null;
        int bestCaptureValue = 0;
        for (Move candidateCapture : movesToConsider) {
            if (candidateCapture.isCapture()) {
                int capturedValue = pieceValue(candidateCapture.captured().type());
                if (capturedValue > bestCaptureValue) {
                    bestCaptureValue = capturedValue;
                    bestCaptureSoFar = candidateCapture;
                }
            }
        }
        if (bestCaptureSoFar != null) {
            return bestCaptureSoFar;
        }

        // 3. Nothing better: any legal move.
        int randomIndex = randomPicker.nextInt(movesToConsider.size());
        return movesToConsider.get(randomIndex);
    }

    /** The usual chess values: pawn 1, knight and bishop 3, rook 5, queen 9. */
    private static int pieceValue(PieceType typeToScore) {
        if (typeToScore == PieceType.PAWN) {
            return 1;
        } else if (typeToScore == PieceType.KNIGHT || typeToScore == PieceType.BISHOP) {
            return 3;
        } else if (typeToScore == PieceType.ROOK) {
            return 5;
        } else if (typeToScore == PieceType.QUEEN) {
            return 9;
        }
        return 0;
        // A king is never captured: the game ends at checkmate first.
    }
}
