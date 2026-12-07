package edu.sfsu.csc413.chess.engine;

import edu.sfsu.csc413.chess.model.Color;
import edu.sfsu.csc413.chess.model.Position;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Perft counts published by the chess programming community, for the three
 * positions in the M8 handout. A wrong count proves a bug in generating,
 * playing, or undoing moves.
 */
class PerftTest {

    @ParameterizedTest(name = "{0}, depth {2}: {3}")
    @CsvSource({
        "Start,      'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1',                1, 20",
        "Start,      'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1',                2, 400",
        "Start,      'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1',                3, 8902",
        "Start,      'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1',                4, 197281",
        "Kiwipete,   'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1',    1, 48",
        "Kiwipete,   'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1',    2, 2039",
        "Kiwipete,   'r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1',    3, 97862",
        "Position 3, '8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1',                              1, 14",
        "Position 3, '8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1',                              2, 191",
        "Position 3, '8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1',                              3, 2812",
        "Position 3, '8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1',                              4, 43238",
    })
    void perftMatchesThePublishedCount(String positionName, String fen, int depth, long publishedCount) {
        Game loadedGame = Fen.load(fen);
        assertEquals(publishedCount, Perft.count(loadedGame, depth), positionName + ", depth " + depth);
    }

    @Test
    @DisplayName("perft leaves the game exactly as it found it")
    void perftLeavesTheGameUnchanged() {
        Game kiwipeteGame = Fen.load("r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1");
        String boardBefore = kiwipeteGame.board().toString();
        List<String> legalMovesBefore = kiwipeteGame.legalMoves().stream().map(Object::toString).sorted().toList();

        Perft.count(kiwipeteGame, 2);

        assertEquals(boardBefore, kiwipeteGame.board().toString());
        assertEquals(Color.WHITE, kiwipeteGame.sideToMove());
        assertEquals(0, kiwipeteGame.history().size());
        assertEquals("KQkq", kiwipeteGame.castlingRights());
        assertNull(kiwipeteGame.enPassantSquare());
        assertEquals(legalMovesBefore,
                kiwipeteGame.legalMoves().stream().map(Object::toString).sorted().toList());
    }

    @Test
    @DisplayName("FEN loading reads the side to move, castling rights and en passant square")
    void fenReadsTheHistoryFields() {
        Game afterE4 = Fen.load("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");

        assertEquals(Color.BLACK, afterE4.sideToMove());
        assertEquals("KQkq", afterE4.castlingRights());
        assertEquals("e3", afterE4.enPassantSquare().toString());
        assertEquals("P", String.valueOf(afterE4.board().pieceAt(Position.parse("e4")).symbol()));
    }
}
