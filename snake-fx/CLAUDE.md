# snake-fx

JavaFX rewrite of `../archive/snake` (AWT). A pet project for trying new
technologies; this is the reference version for any future ports.

## Commands

Standalone Gradle project: run from this directory, there is no root build.

- `./gradlew run` - start the game
- `./gradlew test` - run the tests
- `./gradlew build` - compile, test and package

Java 17 is the source and target level.

## Design

- `Game` holds all rules and state and knows nothing about time or UI. The
  caller decides when to call `step()` and `spawnItem()`. Keep it free of
  JavaFX: this is what makes it testable and portable.
- `GamePane` owns the timing: one `AnimationTimer` drives steps, item spawning
  and the delay before the dead snake is shown. No extra threads, unlike the
  original.
- `FieldView` only draws. `Game.step()` completes at once; the view then animates
  it using `Game.lastMove()` and `progress` (0..1). So on screen the snake is up
  to one step behind the game state.
- `Cell` maps everything on the field to an image; an empty cell is `null`.

## Easy to break

- Rules, scoring, speed, item odds and controls deliberately match the original.
  Check `SnakeBeast` and `BeastGenerator` there before "fixing" something odd.
  Examples: the tail moves before the head, so the head may enter the cell the
  tail has just left; each step uses up one queued key, even a meaningless one.
- Draw at whole pixels with image smoothing off, or the pixel art gets distorted.
- In `FieldView.drawMove` straight pieces are cut along the moving edge, but
  corners stay whole: a cut corner comes apart from the rest of the snake.
- Images are 16x16 GIFs with transparency. Body pieces are shaded by the distance
  from the middle line only; shading their ends brings back dark stripes at the
  joints. Head and tail must match the body where they meet it.
- `Cell.dead()` finds the dead piece by name: every `SNAKE_*` constant needs a
  `DEAD_SNAKE_*` one.
- Keys are handled in event filters on `GamePane` and its controls are not focus
  traversable; otherwise space and arrows would go to the buttons.
- `readme.txt` is the manual shown on the About screen, not developer docs.

Tests cover `Game` and `Cell` only. Check changes in drawing, timing or keys by
running the game.
