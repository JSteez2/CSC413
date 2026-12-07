# M8 Submission

## 1. Group
alone

## 2. Tools
Claude (Claude Opus 5.5)

## 3. The gap
Castling: a king can't castle since it moved, so the engine has to remember
whether if the king moved. En passant: the engine needs to rememebr whether
the pawn jumped two squares on the last move. Game holds the memory, and when
white castles, 2 pieces move, so Board.apply and Board.undo have to change. 

## 4. Requests

### Request #1
"Add engine/Fen.java with public static Game load(String fen), and engine/Perft.java with public static long count(Game game, int depth). 
 count plays every legal move, counts from there, and undoes the move; it must leave the game exactly as it found it. 
 Also write PerftTest with all eleven counts. Read the castling and en passant fields from the FEN, 
 but don't add castling or en passant moves yet. The start-position rows of PerftTest must pass. 
 Do not change or delete any test. Run the tests and show me the result."

What came back: Fen, Game, Perft, PerftTest, all old tests still passed. for the new tests start depths 1 to 4, position 3 dpeth 1, position 3 depth 2, 
all passed. Position 3 depth 3, position 3 depth 4, kiwipete depth 1, kiwipete depth 2, and kiwipete depth 3 failed.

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

## 7. Review

## 8. Comparison
