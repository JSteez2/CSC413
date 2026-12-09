package edu.sfsu.csc413.chess.ai;

import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Move;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomPlayerTest {

    @Test
    @DisplayName("every move a RandomPlayer picks is legal, over 50 random games")
    void everyChosenMoveIsLegal() {
        RandomPlayer randomBot = new RandomPlayer(new Random(413));

        for (int gameNumber = 1; gameNumber <= 50; gameNumber++) {
            Game randomGame = new Game();
            int movesPlayed = 0;
            while (!randomGame.isGameOver() && movesPlayed < 200) {
                Move botMove = randomBot.chooseMove(randomGame);
                assertTrue(randomGame.legalMoves().contains(botMove),
                        "game " + gameNumber + ": illegal move " + botMove);
                randomGame.play(botMove);
                movesPlayed++;
            }
        }
    }

    @Test
    @DisplayName("choosing a move leaves the game unchanged")
    void choosingDoesNotChangeTheGame() {
        Game untouchedGame = new Game();
        String boardBeforeChoosing = untouchedGame.board().toString();

        new RandomPlayer(new Random(7)).chooseMove(untouchedGame);

        assertEquals(boardBeforeChoosing, untouchedGame.board().toString());
        assertEquals(0, untouchedGame.history().size());
    }
}
