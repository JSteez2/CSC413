# M9 Pitch

## 1. Group
- Jaden Deldio (JSteez2): the random computer and hooking it into the game (base goal)
- Gabriel Chi (TrolliedBloke): the greedy player (stretch goal)

## 2. The idea
We're adding a computer opponent that you can play against in our chess engine.

## 3. Why it's interesting
I've only ever done projects that came with step-by-step instructions, never one where I added something random. I want to add things without breaking what works.

## 4. Base goal
A computer that plays random moves, and you can play against it in the swing window.

## 5. Stretch goal
A smarter computer that can find mate in one move, and otherwise take the most important piece.

## 6. How you'll know it works
For the base goal, a test plays 50 random games and checks that every move the computer picks is legal. For the stretch goal, a test loads positions from FEN and checks that it finds the mate in one.

## 7. What it breaks
Before, the engine assumed every move came from a person. Now one side is a computer, so we changed GameController and Main, and the new package is ai.

## 8. Risk
What could stop us is the swing window not working on the demo laptop. If that happens, we'll still show the random computer and its tests.
