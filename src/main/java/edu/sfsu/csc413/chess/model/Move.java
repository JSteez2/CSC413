package edu.sfsu.csc413.chess.model;

/**
 * A single move: which piece went where, and what happened as a result.
 */
public record Move(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo) {

    /** A move to an empty square. */
    public static Move quiet(Position from, Position to, Piece moved) {
        return new Move(from, to, moved, null, null);
    }

    /** A move that removes an enemy piece from the destination square. */
    public static Move capture(Position from, Position to, Piece moved, Piece captured) {
        return new Move(from, to, moved, captured, null);
    }

    /** A pawn reaching the far rank and becoming {@code promotesTo}. */
    public static Move promotion(Position from, Position to, Piece moved, Piece captured, PieceType promotesTo) {
        return new Move(from, to, moved, captured, promotesTo);
    }

    public boolean isCapture() {
        return captured != null;
    }

    public boolean isPromotion() {
        return promotesTo != null;
    }

    /**
     * True if this move is a castle: the king moving two squares sideways.
     * No other king move covers two squares, so that alone identifies it.
     */
    public boolean isCastle() {
        if (moved.type() != PieceType.KING) {
            return false;
        }
        int filesTravelled = to.file() - from.file();
        return filesTravelled == 2 || filesTravelled == -2;
    }

    /** For a castle, the corner the rook starts on: h-file kingside, a-file queenside. */
    public Position castleRookFrom() {
        if (to.file() == 6) {
            return new Position(7, from.rank());
        } else {
            return new Position(0, from.rank());
        }
    }

    /** For a castle, the square the rook lands on: the one the king passed over. */
    public Position castleRookTo() {
        if (to.file() == 6) {
            return new Position(5, from.rank());
        } else {
            return new Position(3, from.rank());
        }
    }

    /** Long algebraic notation, e.g. "e2e4", or "e7e8q" for a promotion. */
    @Override
    public String toString() {
        String text = from.toString() + to.toString();
        if (isPromotion()) {
            text += Character.toLowerCase(promotesTo.symbol());
        }
        return text;
    }
}
