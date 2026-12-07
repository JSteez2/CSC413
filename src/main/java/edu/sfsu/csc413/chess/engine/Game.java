package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.factory.BoardFactory;
import edu.sfsu.csc413.chess.model.Board;
import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Move;
import edu.sfsu.csc413.chess.model.PieceType;
import edu.sfsu.csc413.chess.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One game of chess: the board, whose turn it is, and the moves played so far.
 *
 * <p>Everything outside the engine — the console view, the controller,
 * eventually an AI — talks to this class and to nothing behind it. The view
 * never applies a move to a {@link Board} directly. That single rule is what
 * will let us swap the console for a graphical UI later without changing a
 * line of the rules.
 *
 * <p>{@code Game} is built by composition: it <em>has</em> a board, a history,
 * and a side to move, and it owns all three. Nothing else holds them.
 */
public class Game {

    private final Board board;

    private final List<Move> history = new ArrayList<>();

    /**
     * The castling rights as they were just before each move in history, so
     * undo can put them back exactly.
     */
    private final List<String> castlingRightsBeforeEachMove = new ArrayList<>();

    /**
     * The en passant square as it was just before each move in history (null
     * when there was none), so undo can put it back.
     */
    private final List<Position> enPassantSquareBeforeEachMove = new ArrayList<>();

    private Color sideToMove;

    /**
     * The castles not yet ruled out, written the FEN way: some of "KQkq"
     * (K white kingside, Q white queenside, k and q for black), or "-" for
     * none. This is history the board can't show.
     */
    private String castlingRights = "-";

    /**
     * The square a pawn skipped over on the last move, if it moved two
     * squares; null otherwise. Also history the board can't show.
     */
    private Position enPassantSquare;

    /**
     * Starts a game from the standard opening position.
     */
    public Game() {
        this(BoardFactory.standard(), Color.WHITE, "KQkq", null);
    }

    /**
     * Starts a game from a given position — used by tests and FEN loading.
     */
    public Game(Board board, Color sideToMove) {
        this.board = board;
        this.sideToMove = sideToMove;
    }

    /**
     * Starts a game from a position that also says which castles are still
     * possible and which square, if any, can be captured en passant. Used by
     * {@link Fen#load}.
     */
    public Game(Board board, Color sideToMove, String castlingRights, Position enPassantSquare) {
        this(board, sideToMove);
        this.castlingRights = castlingRights;
        this.enPassantSquare = enPassantSquare;
    }

    /** The castles not yet ruled out, such as "KQkq", or "-" for none. */
    public String castlingRights() {
        return castlingRights;
    }

    /** The square a pawn just skipped over, or null if there is none. */
    public Position enPassantSquare() {
        return enPassantSquare;
    }

    public Board board() {
        return board;
    }

    public Color sideToMove() {
        return sideToMove;
    }

    /**
     * The moves played so far, oldest first.
     *
     * <p>Returns a copy. The list {@code Game} keeps is private, and handing it
     * out would let any caller rewrite the game's past.
     */
    public List<Move> history() {
        return List.copyOf(history);
    }

    /**
     * Every move the side to move may play right now.
     *
     * <p>At M3 "legal" means the right colour and the right geometry: every
     * pseudo-legal move of every piece belonging to {@link #sideToMove()}. King
     * safety arrives in M5 and tightens this method without changing its name
     * or its callers.
     */
    public List<Move> legalMoves() {
        List<Move> everyLegalMove = new ArrayList<>(MoveGenerator.legalMoves(board, sideToMove));
        // MoveGenerator does the work; Game passes its board and turn.
        everyLegalMove.addAll(MoveGenerator.castlingMoves(board, sideToMove, castlingRights));
        // Castling needs history the board can't show, so Game passes its castling rights too.
        everyLegalMove.addAll(MoveGenerator.enPassantMoves(board, sideToMove, enPassantSquare));
        // So does en passant: Game passes the square a pawn just skipped, if any.
        return everyLegalMove;
    }

    /**
     * How the game stands for the side to move. Game asks MoveGenerator,
     * the same way legalMoves() does.
     */
    public GameStatus status() {
        GameStatus boardOnlyStatus = MoveGenerator.status(board, sideToMove);
        if (boardOnlyStatus == GameStatus.STALEMATE && !legalMoves().isEmpty()) {
            return GameStatus.IN_PROGRESS;
            // MoveGenerator can't see castles or en passant; if one is the only move, it's not stalemate.
        }
        return boardOnlyStatus;
    }

    /**
     * True when the game has ended in checkmate or stalemate.
     */
    public boolean isGameOver() {
        return status().isGameOver();
    }

    /**
     * Finds the legal move matching notation such as {@code "e2e4"} or
     * {@code "e7e8q"}, if there is one.
     *
     * <p>Returning an {@link Optional} rather than null or an exception says
     * plainly that "no such move" is an ordinary outcome here — the player
     * simply typed something they cannot play — and it makes the caller deal
     * with that case.
     */
    public Optional<Move> findLegalMove(String notation) {
        for (Move move : legalMoves()) {
            if (move.toString().equalsIgnoreCase(notation)) {
                return Optional.of(move);
            }
        }
        return Optional.empty();
    }

    /**
     * Plays a move and passes the turn.
     *
     * @throws IllegalArgumentException if the move is not currently legal —
     *         a programming error, since callers should choose from
     *         {@link #legalMoves()}
     */
    public void play(Move move) {
        if (!legalMoves().contains(move)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        board.apply(move);
        history.add(move);
        castlingRightsBeforeEachMove.add(castlingRights);
        // Remember the rights as they were, so undo can restore them.
        castlingRights = rightsLeftAfter(move);
        enPassantSquareBeforeEachMove.add(enPassantSquare);
        // Remember the en passant square as it was, so undo can restore it.
        enPassantSquare = squareSkippedBy(move);
        sideToMove = sideToMove.opposite();
    }

    /**
     * The castling rights left once {@code playedMove} is played. A king move
     * loses both of that side's castles. A move from or to a rook's corner
     * loses that castle: either the rook moved, or it was captured.
     */
    private String rightsLeftAfter(Move playedMove) {
        String rightsStillLeft = castlingRights;
        if (playedMove.moved().type() == PieceType.KING) {
            if (playedMove.moved().color() == Color.WHITE) {
                rightsStillLeft = rightsStillLeft.replace("K", "").replace("Q", "");
            } else {
                rightsStillLeft = rightsStillLeft.replace("k", "").replace("q", "");
            }
        }
        rightsStillLeft = withoutCornerRight(rightsStillLeft, playedMove.from());
        rightsStillLeft = withoutCornerRight(rightsStillLeft, playedMove.to());
        if (rightsStillLeft.isEmpty() || rightsStillLeft.equals("-")) {
            return "-";
        }
        return rightsStillLeft.replace("-", "");
    }

    /**
     * The square a pawn skipped over if {@code playedMove} is a two-square
     * pawn move; null after any other move, because the chance to capture en
     * passant lasts one move only.
     */
    private static Position squareSkippedBy(Move playedMove) {
        if (playedMove.moved().type() != PieceType.PAWN) {
            return null;
        }
        int ranksTravelled = playedMove.to().rank() - playedMove.from().rank();
        if (ranksTravelled != 2 && ranksTravelled != -2) {
            return null;
        }
        int skippedRank = (playedMove.from().rank() + playedMove.to().rank()) / 2;
        return new Position(playedMove.from().file(), skippedRank);
    }

    /** {@code rightsToTrim} without the castle that uses the rook in {@code touchedSquare}, if it is a corner. */
    private static String withoutCornerRight(String rightsToTrim, Position touchedSquare) {
        String cornerName = touchedSquare.toString();
        if (cornerName.equals("h1")) {
            return rightsToTrim.replace("K", "");
        } else if (cornerName.equals("a1")) {
            return rightsToTrim.replace("Q", "");
        } else if (cornerName.equals("h8")) {
            return rightsToTrim.replace("k", "");
        } else if (cornerName.equals("a8")) {
            return rightsToTrim.replace("q", "");
        }
        return rightsToTrim;
    }

    /**
     * Takes back the most recent move, returning it if there was one.
     *
     * <p>Undo costs us almost nothing because {@link Move} already records what
     * was captured. In Week 10 this becomes the Command pattern proper.
     */
    public Optional<Move> undoLastMove() {
        if (history.isEmpty()) {
            return Optional.empty();
        }
        Move last = history.remove(history.size() - 1);
        board.undo(last);
        castlingRights = castlingRightsBeforeEachMove.remove(castlingRightsBeforeEachMove.size() - 1);
        // Put the castling rights back exactly as they were before this move.
        enPassantSquare = enPassantSquareBeforeEachMove.remove(enPassantSquareBeforeEachMove.size() - 1);
        // And the en passant square too.
        sideToMove = sideToMove.opposite();
        return Optional.of(last);
    }
}

