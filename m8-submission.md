# M8 Submission

## 1. Group
alone

## 2. Tools
Claude (Claude Opus 5.5)

## 3. The gap
Castling: a king can't castle since it moved, so the engine has to remember
whether the king moved. En passant: the engine needs to remember whether
the pawn jumped two squares on the last move. Game holds the memory, and when
white castles, 2 pieces move, so Board.apply and Board.undo have to change. 

## 4. Requests

### Request #1
"Add engine/Fen.java with public static Game load(String fen), and engine/Perft.java with public static long count(Game game, int depth). 
 count plays every legal move, counts from there, and undoes the move; it must leave the game exactly as it found it. 
 Also write PerftTest with all eleven counts from the M8 handout. Read the castling and en passant fields from the FEN, 
 but don't add castling or en passant moves yet. The start-position rows of PerftTest must pass. 
 Do not change or delete any test. Run the tests and show me the result."

What came back: Fen, Game, Perft, PerftTest, all old tests still passed. for the new tests start depths 1 to 4, position 3 depth 1, position 3 depth 2, 
all passed. Position 3 depth 3, position 3 depth 4, kiwipete depth 1, kiwipete depth 2, and kiwipete depth 3 failed.

### Request #2
"Add castling. A castle moves the king two squares and the rook beside it; it is legal only if the right is still in castlingRights, 
 the squares between are empty, and the king is not in check, does not pass through an attacked square, and does not land on one. 
 Update castlingRights when a king or rook moves or a rook is captured, and restore it on undo. Kiwipete depth 1 must pass. 
 Do not change or delete any test. Run the tests and show me the result."

What came back: Move, Board, MoveGenerator, Game changed, old tests still passed, kiwi depth gives 48 now, it passed, kiwi depth 2 and 3 don't pass, position 3 depths 3 and 4 don't pass

### Request #3
"Add en passant. Set enPassantSquare when a pawn moves two squares and clear it after any other move. A pawn may capture onto that square on the very next move only; the captured pawn is removed from beside it, not from the landing square. Restore enPassantSquare and the captured pawn on undo. All eleven PerftTest rows must pass. Do not change or delete any test. Run the tests and show me the result."

What came back: Move, board, move generator, game. Old tests still passed, kiwi depth 2, kiwipete 3, position 3 depth 3, position 3 depth 4 passed now. All 11 perft rows now pass

## 5. The first red

| Position | Depth | Published | Mine |
|---|---|---|---|
| Kiwipete | 1 | 48 | 46 |
| Kiwipete | 2 | 2039 | 1865 |
| Kiwipete | 3 | 97862 | 86585 |
| Position 3 | 3 | 2812 | 2810 |
| Position 3 | 4 | 43238 | 43087 |

Engine doesn't have castling yet so moves king: e1 to g1 and rook h1 to f1 are missing, along with king e1 to c1, and rook a1 to d1 on the queenside.
En passant is also missing that's why position 3 failed at depth 3 and 4.

## 6. A bug perft found
The rule i broke was a king may not castle through an attacked square in line 114 inside MoveGenerator.java. kiwipete 2 depth count went up by 2 while kiwipete depth 3 went up by 207. The counts changed because the engine counted castles that should have been illegal. I put the line back with git checkout and ./mvnw test showed BUILD SUCCESS again.

## 7. Review
Line 114 in MoveGenerator.java: `&& !isAttacked(board, kingPassesOver, enemyColor)` stops the king from castling through an attacked square. I checked it by deleting it. Kiwipete depth 2 went up by 2 and depth 3 by 207. I put it back and the tests passed. I kept it.

Line 97 in Board.java:
```
if (move.isEnPassant()) {
    place(move.to(), null);
    place(move.enPassantVictimSquare(), move.captured());
}
```
when undoing en passant, it empties the landing square and puts the captured pawn back beside it. I checked that all Kiwipete and Position 3 rows pass, and perft undoes every move it tries. I kept it.

Lines 257 and 259 in Game.java:
```
castlingRights = castlingRightsBeforeEachMove.remove(...);
enPassantSquare = enPassantSquareBeforeEachMove.remove(...);
```
it puts the castling rights and the en passant square back to what they were before the move. I checked that the test "perftLeavesTheGameUnchanged" runs perft on Kiwipete, then checks that the castling rights are still KQkq and the en passant square is still empty. It passes and I kept it.

## 8. Comparison
My version uses a string to store castling rights. The second version uses 4 true/false switches. My version uses two lists one for rights, one for the en passant square while the other one uses one list of a "SavedState" bundle holding all values. I would pick the second version because with one bundle per move, you can't forget to save or restore one piece.
