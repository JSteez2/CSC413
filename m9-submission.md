# M9 Submission

## 1. Group
- Jaden Deldio (JSteez2): the random computer and hooking it into the game (base goal)
- Gabriel Chi (TrolliedBloke): the greedy player (stretch goal)

## 2. What we built
Base goal: a computer that plays random moves; you play white and it answers as black. Stretch goal: a greedy computer that finds mate in one and otherwise takes the most valuable piece.

How to run it:

    ./mvnw test
    java -cp target/classes edu.sfsu.csc413.chess.Main swing computer
    java -cp target/classes edu.sfsu.csc413.chess.Main swing greedy

## 3. The check
The tests are in the ai and view test folders. RandomPlayerTest plays 50 games and every move is legal. GreedyPlayerTest checks it finds mate in one move. All of M8's tests and perft still pass, and ./mvnw test shows BUILD SUCCESS.

## 4. What doesn't work
- The computer always plays black. You can't pick white for it from Main.
- The greedy player only looks one move ahead, so it can lose its own queen right after taking something.
- Gabriel's first commit (ac37130) had empty files, so his code went in from Jaden's laptop (64f211e).
- The pitch was turned in late, after the Dec 3 deadline.
- The new piece pictures (PieceDrawer, and the change in SwingView) weren't in the pitch.

---

## Jaden Deldio

### 5. Tools
Claude (Claude Opus 5.5), in the Claude app.

### 6. What it broke
My part broke the assumption that every move came from a person. I added ComputerPlayer and RandomPlayer in the new ai package, and changed GameController (the computer answers after my move at line 114, and undo takes back two moves at line 161) and Main (the computer option at line 35).

### 7. Requests
1. "Ok split it so that I can push my stuff first then he could push his because he's still at work"
   What came back: computerplayer, randomplayer, randomplayertest, gamecontroller, main, and computeropponenttest
2. "can you do that"
   What came back: greedy option
3. "would it be possible for you to make the pawns, rooks, etc look like their pieces?"
   What came back: piecedrawer, swingview

### 8. Review
1. RandomPlayer.java:30, `int pickedIndex = moveRoller.nextInt(movesAvailable.size());`
   It picks a random move from the list of legal moves. I checked it with RandomPlayerTest, which plays 50 games and every move was legal. I kept it.
2. GameController.java:161, undo against the computer.
   When I undo, it takes back two moves, mine and the computer's, so it's my turn again. I checked it with ComputerOpponentTest: after e2e4 and undo, the history is empty. I kept it.

---

## Gabriel Chi

### 5. Tools
TODO (Gabriel)

### 6. What it broke
TODO (Gabriel)

### 7. Requests
TODO (Gabriel)

### 8. Review
TODO (Gabriel)
