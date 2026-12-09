package edu.sfsu.csc413.chess.view;

import edu.sfsu.csc413.chess.ai.RandomPlayer;
import edu.sfsu.csc413.chess.engine.Game;
import edu.sfsu.csc413.chess.model.Color;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The controller answers the person's move with the computer's. */
class ComputerOpponentTest {

    /** A view that draws nothing and remembers its messages. */
    private static class SilentView implements BoardView {
        final List<String> shownMessages = new ArrayList<>();

        @Override
        public void render(Game game) {
        }

        @Override
        public void showMessage(String message) {
            shownMessages.add(message);
        }

        @Override
        public void start(GameController controller) {
        }
    }

    @Test
    @DisplayName("after the person moves, the computer answers, and it's the person's turn again")
    void computerAnswersTheMove() {
        Game vsComputerGame = new Game();
        SilentView silentView = new SilentView();
        GameController vsComputerController = new GameController(
                vsComputerGame, silentView, new RandomPlayer(new Random(1)), Color.BLACK);

        vsComputerController.handle(new PlayerAction.Move("e2e4"));

        assertEquals(2, vsComputerGame.history().size());
        assertEquals(Color.WHITE, vsComputerGame.sideToMove());
        assertTrue(silentView.shownMessages.get(0).startsWith("Computer plays "));
    }

    @Test
    @DisplayName("undo against the computer takes back both moves")
    void undoTakesBackBothMoves() {
        Game undoGame = new Game();
        GameController undoController = new GameController(
                undoGame, new SilentView(), new RandomPlayer(new Random(2)), Color.BLACK);

        undoController.handle(new PlayerAction.Move("e2e4"));
        undoController.handle(new PlayerAction.Undo());

        assertEquals(0, undoGame.history().size());
        assertEquals(Color.WHITE, undoGame.sideToMove());
    }
}
