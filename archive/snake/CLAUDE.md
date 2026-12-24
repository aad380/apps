# archive/snake

The original Snake game in Java AWT, kept as an archive. New features go to
`../../snake-fx`, the JavaFX rewrite. Here prefer small fixes, and keep the old
code style and AWT 1.0 API (`action`, `keyDown`, `resize`, ...): don't modernize it.

This code is also the reference for the game rules that snake-fx follows.

## Commands

Standalone Gradle project: run from this directory, there is no root build.

- `./gradlew runJar` - build the jar and start the game
- `./gradlew build` - compile and package

Java 17 is the source and target level. Deprecation warnings are expected.
There are no tests: check changes by running the game.

## Where things are

- `Snake` - `main`, the window
- `SnakeGame` - buttons, status line, keys, start / pause / restart
- `SnakeBeast` - the snake's thread: movement, collisions, scoring
- `BeastGenerator` - the thread that puts random items on the field
- `GameSpace` - the field: holds the cells and draws them
- `Cell` - cell ids, types and images

## Easy to break

- The snake and the generator run in their own threads. Stop them with
  `terminate()` and the `pause` flag, never `Thread.stop/suspend/resume`.
- `SnakeGame.doRestart()` joins both threads and must not hold the `SnakeGame`
  lock while waiting: the snake may be blocked in the synchronized `printStatus`.
- `deltaX` / `deltaY` store, for each snake cell, the direction to the next piece
  towards the head. The tail and `killSnake()` follow them.
- Load resources with `/`, not `File.separator`, or they won't be found in the jar.
- Images are shared with snake-fx as copies. When an image changes there, copy it
  here too (`Blank.gif` and `Face.gif` exist only here).
- `readme.txt` is the manual shown on the About screen, not developer docs.
