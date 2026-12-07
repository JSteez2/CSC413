package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.Piece;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates the moves a side may play in a given position.
 *
 * <p>This class exists because of a question no single piece can answer. A
 * piece knows how it moves; it does not know the rule that applies to every
 * piece at once: <strong>you may not leave your own king attacked.</strong>
 * That rule needs the whole board, and it arrives in M5. This week the class
 * is where the generation loop lives, moved out of {@code Game}, so that when
 * the rule arrives it has a home.
 *
 * <p>Notice what this class is not. It holds no state: no board, no side to
 * move, no history. Everything it needs arrives as a parameter, so its methods
 * are {@code static} and it cannot be instantiated. Ask it the same question
 * about the same board twice and you get the same answer.
 *
 * <p>Nothing outside the {@code engine} package needs this class. The view and
 * {@code Main} talk to {@link Game}, which decides what "legal" means. That is
 * why one of the two methods below has no access modifier.
 */
public final class MoveGenerator {

    private MoveGenerator() {
    }

    /**
     * Every move {@code color} may legally play in the given position.
     *
     * <p>A pseudo-legal move is kept only if it does not leave {@code color}'s
     * own king in check. The only way to find out is to try it: each candidate
     * is applied to the board, checked, and undone before the next one is
     * tried, so the caller's board is exactly as it was when this returns.
     * {@code Game.legalMoves()} calls this and did not change when it tightened.
     */
    public static List<Move> legalMoves(Board board, Color color) {
        List<Move> safeMoves = new ArrayList<>();
        // An empty list to collect the moves that pass the king-safety test.
        for (Move triedMove : pseudoLegalMoves(board, color)) {
            // Try every move the pieces say they can make.
            board.apply(triedMove);
            // Play the move on the board for a moment.
            boolean kingLeftExposed = isInCheck(board, color);
            // After playing it, is our own king attacked?
            board.undo(triedMove);
            // Take the move back right away, before deciding anything.
            if (!kingLeftExposed) {
                // The king is safe after this move...
                safeMoves.add(triedMove);
                // ...so it is a legal move: keep it.
            }
        }
        return safeMoves;
        // Every move we kept; the board is back the way we found it.
    }

    /**
     * The castles {@code castlingColor} may play right now, given the rights
     * still left in {@code rightsLeft} (FEN letters, such as "KQkq").
     *
     * <p>A castle is allowed only if: the right is still there, the king and
     * that rook are on their home squares, every square between them is
     * empty, the king is not in check, and the square the king passes over
     * and the square it lands on are not attacked.
     */
    public static List<Move> castlingMoves(Board board, Color castlingColor, String rightsLeft) {
        List<Move> castles = new ArrayList<>();

        int homeRank;
        char kingsideLetter;
        char queensideLetter;
        if (castlingColor == Color.WHITE) {
            homeRank = 0;
            kingsideLetter = 'K';
            queensideLetter = 'Q';
        } else {
            homeRank = 7;
            kingsideLetter = 'k';
            queensideLetter = 'q';
        }

        Position kingHomeSquare = new Position(4, homeRank);
        Piece pieceOnKingHome = board.pieceAt(kingHomeSquare);
        if (pieceOnKingHome == null
                || pieceOnKingHome.type() != PieceType.KING
                || pieceOnKingHome.color() != castlingColor) {
            return castles;
            // No king of ours on e1/e8, so no castle at all.
        }

        Color enemyColor = castlingColor.opposite();
        if (isAttacked(board, kingHomeSquare, enemyColor)) {
            return castles;
            // You may not castle out of check.
        }

        if (rightsLeft.indexOf(kingsideLetter) >= 0) {
            Position kingsideRookCorner = new Position(7, homeRank);
            Position kingPassesOver = new Position(5, homeRank);
            Position kingLandsOn = new Position(6, homeRank);
            boolean rookIsHome = isOurRook(board, kingsideRookCorner, castlingColor);
            boolean pathIsEmpty = board.isEmpty(kingPassesOver) && board.isEmpty(kingLandsOn);
            if (rookIsHome && pathIsEmpty
                    && !isAttacked(board, kingPassesOver, enemyColor)
                    && !isAttacked(board, kingLandsOn, enemyColor)) {
                castles.add(Move.quiet(kingHomeSquare, kingLandsOn, pieceOnKingHome));
            }
        }

        if (rightsLeft.indexOf(queensideLetter) >= 0) {
            Position queensideRookCorner = new Position(0, homeRank);
            Position queensideKingPassesOver = new Position(3, homeRank);
            Position queensideKingLandsOn = new Position(2, homeRank);
            Position squareNextToRook = new Position(1, homeRank);
            boolean queensideRookIsHome = isOurRook(board, queensideRookCorner, castlingColor);
            boolean queensidePathIsEmpty = board.isEmpty(queensideKingPassesOver)
                    && board.isEmpty(queensideKingLandsOn)
                    && board.isEmpty(squareNextToRook);
            // The b-file square must be empty for the rook to pass, but it may be attacked.
            if (queensideRookIsHome && queensidePathIsEmpty
                    && !isAttacked(board, queensideKingPassesOver, enemyColor)
                    && !isAttacked(board, queensideKingLandsOn, enemyColor)) {
                castles.add(Move.quiet(kingHomeSquare, queensideKingLandsOn, pieceOnKingHome));
            }
        }

        return castles;
    }

    /**
     * The en passant captures {@code capturingColor} may play right now. Only
     * possible when {@code skippedSquare} is not null: the square an enemy
     * pawn skipped over on the move just played.
     *
     * <p>Each capture is tried on the board and kept only if it leaves our
     * king safe. En passant removes two pawns from one rank, which can open a
     * line onto the king that was blocked before.
     */
    public static List<Move> enPassantMoves(Board board, Color capturingColor, Position skippedSquare) {
        List<Move> enPassantCaptures = new ArrayList<>();
        if (skippedSquare == null) {
            return enPassantCaptures;
        }
        int pawnDirection = capturingColor.pawnDirection();

        for (int sideOffset : new int[] { -1, 1 }) {
            Position capturerSquare = skippedSquare.offsetOrNull(sideOffset, -pawnDirection);
            // One rank behind the skipped square (from the capturer's side), one file to the side.
            if (capturerSquare == null) {
                continue;
            }
            Piece possibleCapturer = board.pieceAt(capturerSquare);
            if (possibleCapturer == null
                    || possibleCapturer.type() != PieceType.PAWN
                    || possibleCapturer.color() != capturingColor) {
                continue;
            }
            Position jumpedPawnSquare = new Position(skippedSquare.file(), capturerSquare.rank());
            Piece jumpedPawn = board.pieceAt(jumpedPawnSquare);
            if (jumpedPawn == null
                    || jumpedPawn.type() != PieceType.PAWN
                    || jumpedPawn.color() == capturingColor) {
                continue;
            }

            Move candidateCapture = Move.enPassantCapture(capturerSquare, skippedSquare, possibleCapturer, jumpedPawn);
            board.apply(candidateCapture);
            boolean kingExposedAfterCapture = isInCheck(board, capturingColor);
            board.undo(candidateCapture);
            if (!kingExposedAfterCapture) {
                enPassantCaptures.add(candidateCapture);
            }
        }
        return enPassantCaptures;
    }

    /** True if a rook of {@code rookColor} stands on {@code cornerSquare}. */
    private static boolean isOurRook(Board board, Position cornerSquare, Color rookColor) {
        Piece pieceInCorner = board.pieceAt(cornerSquare);
        return pieceInCorner != null
                && pieceInCorner.type() == PieceType.ROOK
                && pieceInCorner.color() == rookColor;
    }

    /**
     * How the game stands for the side to move: still going, in check,
     * checkmate, or stalemate.
     */
    public static GameStatus status(Board board, Color sideToMove) {
        boolean isInCheck = isInCheck(board, sideToMove);
        boolean hasLegalMove = !legalMoves(board, sideToMove).isEmpty();

        if (isInCheck && hasLegalMove) {
            return GameStatus.CHECK;
        } else if (isInCheck && !hasLegalMove) {
            return GameStatus.CHECKMATE;
        } else if (!isInCheck && !hasLegalMove) {
            return GameStatus.STALEMATE;
        } else {
            return GameStatus.IN_PROGRESS;
        }
    }

    /**
     * True if {@code color}'s king is attacked by the other colour.
     *
     * <p>A side with no king on the board is never in check. Tests build
     * positions without kings all the time, so that is a normal case.
     */
    public static boolean isInCheck(Board board, Color color) {
        Position whereKingStands = board.kingPosition(color);
        // Find where this colour's king is standing.
        if (whereKingStands == null) {
            // No king on the board at all...
            return false;
            // ...so nothing can be checking it.
        }
        Color opponentColor = color.opposite();
        // The side that could be attacking our king.
        return isAttacked(board, whereKingStands, opponentColor);
        // In check means: the enemy attacks the king's square.
    }

    /**
     * True if any piece of colour {@code attacker} attacks {@code target}.
     *
     * <p>"Attacks", not "could move there": a pawn moves straight ahead but
     * attacks only diagonally. Each piece is asked through
     * {@code Piece.attacks}, which {@code Pawn} overrides, so this method never
     * asks what kind of piece it is looking at.
     */
    public static boolean isAttacked(Board board, Position target, Color attacker) {
        for (Position enemySquare : board.positionsOf(attacker)) {
            // Look at every square that holds one of the attacker's pieces.
            Piece enemyPiece = board.pieceAt(enemySquare);
            // Get the piece standing there.
            if (enemyPiece.attacks(board, enemySquare, target)) {
                // Ask the piece itself whether it attacks the target square.
                return true;
                // One attacker is enough.
            }
        }
        return false;
        // No piece of that colour attacks the target.
    }

    /**
     * Every geometrically possible move for {@code color}, king safety aside.
     *
     * <p>This is the loop from session 6 §3 and M3's {@code Game.legalMoves()},
     * moved here unchanged. Note how little it knows: it never asks what kind
     * of piece it is looking at. It asks each piece for its own moves.
     *
     * <p>Package-private on purpose. Only {@code Game} and this class's tests,
     * both in {@code engine}, may call it. A view that wants the moves asks
     * {@code Game}.
     */
    static List<Move> pseudoLegalMoves(Board board, Color color) {
        List<Move> moves = new ArrayList<>();
        // An empty list to collect every move we find.
        for (Position from : board.positionsOf(color)) {
            // Each square that holds one of this colour's pieces.
            moves.addAll(board.pieceAt(from).pseudoLegalMoves(board, from));
            // Ask that piece for its own moves, and add them all.
        }
        return moves;
        // Hand back everything we collected.
    }
}
