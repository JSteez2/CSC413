package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;

/**
 * Loads a whole position from FEN (Forsyth-Edwards Notation), not just the
 * board.
 *
 * <p>A FEN has six fields separated by spaces, for example
 * {@code rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1}:
 * the pieces, the side to move, the castling rights, the en passant square,
 * the halfmove clock, and the move number. The last two are ignored here.
 * The pieces are read by {@link BoardFactory#fromFen}; this class reads the
 * other fields, which are history the board can't show.
 */
public final class Fen {

    private Fen() {
    }

    /**
     * The game described by {@code fen}.
     *
     * @throws IllegalArgumentException if a field is malformed
     */
    public static Game load(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN is empty");
        }
        String[] fenFields = fen.trim().split("\\s+");

        Board loadedBoard = BoardFactory.fromFen(fenFields[0]);

        Color loadedSideToMove = Color.WHITE;
        if (fenFields.length > 1) {
            if (fenFields[1].equals("w")) {
                loadedSideToMove = Color.WHITE;
            } else if (fenFields[1].equals("b")) {
                loadedSideToMove = Color.BLACK;
            } else {
                throw new IllegalArgumentException("Side to move must be w or b, not " + fenFields[1]);
            }
        }

        String loadedCastlingRights = "-";
        if (fenFields.length > 2) {
            loadedCastlingRights = fenFields[2];
            if (!loadedCastlingRights.equals("-")) {
                for (char rightLetter : loadedCastlingRights.toCharArray()) {
                    if ("KQkq".indexOf(rightLetter) < 0) {
                        throw new IllegalArgumentException("Unknown castling right: " + rightLetter);
                    }
                }
            }
        }

        Position loadedEnPassantSquare = null;
        if (fenFields.length > 3 && !fenFields[3].equals("-")) {
            loadedEnPassantSquare = Position.parse(fenFields[3]);
        }

        return new Game(loadedBoard, loadedSideToMove, loadedCastlingRights, loadedEnPassantSquare);
    }
}
