# DECISIONS

## 1. Castling rights

**Context.** Castling: a king can't castle since it moved, so the engine has to remember whether the king moved.

**Options.** My version uses a string to store castling rights. The second version uses 4 true/false switches.

**Decision.** Game holds the memory (Game.java). My version uses a string to store castling rights. A letter gets removed from "KQkq". The king moving removes both of that side's letters, and a rook moving or being captured removes just its one letter.

**How we'd know it's wrong.** kiwi depth gives 48 now, it passed. kiwipete 2 depth count went up by 2 while kiwipete depth 3 went up by 207 when I broke it, the engine counted castles that should have been illegal.

## 2. En passant

**Context.** En passant: the engine needs to remember whether the pawn jumped two squares on the last move.

**Options.** Way A: I kept a variable in Game, enPassantSquare, that holds the skipped square or not. Way B didn't store anything. Just look at the last move in history and check whether it was a pawn jumping two squares. I didn't use Way B because after loading a FEN, the history is empty, so it can't see that en passant is possible, and it would miss that capture.

**Decision.** Way A, in Game.java. Set enPassantSquare when a pawn moves two squares and clear it after any other move.

**How we'd know it's wrong.** kiwi depth 2, kiwipete 3, position 3 depth 3, position 3 depth 4 passed now.

## 3. Castle and en passant as a Move, and undo

**Context.** when white castles, 2 pieces move, so Board.apply and Board.undo have to change.

**Options.** A flag in Move, or no flag. En passant needs a flag in Move because without it, undo would put the captured pawn back on the e6 square instead of e5. A castle doesn't need one: the king moves 2 squares, it doesn't move that far any other time.

**Decision.** Move.java: a castle is a normal king Move and isCastle() checks for 2 squares; en passant has the enPassant flag. Board.java: when undoing en passant, it empties the landing square and puts the captured pawn back beside it. Game.java undoLastMove: it puts the castling rights and the en passant square back to what they were before the move.

**How we'd know it's wrong.** the test perftLeavesTheGameUnchanged runs perft on Kiwipete, then checks that the castling rights are still KQkq and the en passant square is still empty.

## 4. Computer opponent: ComputerPlayer and GameController (Jaden Deldio)

**Context.** Before M9, the engine assumed every move came from a person. To play against the computer, the game needed a way for one side to pick its own move.

**Options.** Option A was putting the random-move code inside GameController. Option B was a ComputerPlayer interface. I picked B because when Gabriel added the greedy player, he didn't have to change GameController.

**Decision.** ComputerPlayer has one method, chooseMove. GameController calls it in playComputerMove when isComputersTurn() is true, after the person makes a move (GameController.java line 114).

**How we'd know it's wrong.** If it were wrong, RandomPlayerTest would fail because the computer picked an illegal move, or ComputerOpponentTest would fail because the computer didn't move after my move.

## 5. Greedy player: mate first, then the best capture (Gabriel Chi)

**Context.** Jaden's RandomPlayer picks any legal move, so it never tries to win.
I wanted a computer that at least checkmates when it can, and takes free pieces.

**Options.** Option A was checking captures first. Option B was checking mate first.
I picked B because winning the game is worth more than winning a piece.

**Decision.** In GreedyPlayer.java, it checks for mate in one at line 49, then the
best capture at line 64, then a random move at line 73. To find mate, it plays each
move, checks for checkmate, then undoes it.

**How we'd know it's wrong.** If it were wrong, GreedyPlayerTest would fail: it
wouldn't find the mate in the back-rank and Scholar's mate positions, or it would
take the pawn instead of the queen.

### 5. Tools
Claude (Claude Opus 5.5), through Jaden's chat.

### 6. What it broke
My part added GreedyPlayer and GreedyPlayerTest in the ai package, and the greedy
option in Main (line 32). It didn't need any change to GameController, because it
uses Jaden's ComputerPlayer interface.

### 7. Requests
I asked Claude to create the GreedyPlayer and GreedyPlayerTest files. What came back was GreedyPlayer and
GreedyPlayerTest. My first commit (ac37130) had empty files (0 bytes), so the code
was committed from Jaden's laptop (64f211e).

### 8. Review
1. GreedyPlayer.java:49, the mate check. It plays each move, checks for mate, then
   undoes it. I checked it with GreedyPlayerTest, where it found a1a8 and h5f7. I kept it.
2. GreedyPlayer.java:64, the best capture. It keeps the capture worth the most
   (pawn 1, queen 9). I checked it with the queen-over-pawn test, where it picked
   d2d5. I kept it.
