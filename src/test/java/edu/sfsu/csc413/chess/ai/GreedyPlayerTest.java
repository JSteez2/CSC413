package edu.sfsu.csc413.chess.ai;

import edu.sfsu.csc413.chess.engine.Fen;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Positions with one right answer, loaded from FEN. */
class GreedyPlayerTest {

    private final GreedyPlayer greedyPlayer = new GreedyPlayer(new Random(413));

    @Test
    @DisplayName("finds a back-rank mate in one")
    void findsBackRankMate() {
        Game backRankGame = Fen.load("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1");

        Move chosenMove = greedyPlayer.chooseMove(backRankGame);

        assertEquals("a1a8", chosenMove.toString());
    }

    @Test
    @DisplayName("finds Scholar's mate in one")
    void findsScholarsMate() {
        Game scholarsGame = Fen.load("r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4");

        Move chosenMove = greedyPlayer.chooseMove(scholarsGame);

        assertEquals("h5f7", chosenMove.toString());
    }

    @Test
    @DisplayName("takes the queen rather than the pawn")
    void takesTheMostValuablePiece() {
        Game queenOrPawnGame = Fen.load("4k3/8/8/3q4/8/8/p2R4/4K3 w - - 0 1");

        Move chosenMove = greedyPlayer.chooseMove(queenOrPawnGame);

        assertEquals("d2d5", chosenMove.toString());
    }

    @Test
    @DisplayName("chooses a legal move and leaves the game as it found it")
    void leavesTheGameUnchanged() {
        Game startGame = new Game();
        String boardBefore = startGame.board().toString();

        Move chosenMove = greedyPlayer.chooseMove(startGame);

        assertTrue(startGame.legalMoves().contains(chosenMove));
        assertEquals(boardBefore, startGame.board().toString());
        assertEquals(0, startGame.history().size());
    }
}
