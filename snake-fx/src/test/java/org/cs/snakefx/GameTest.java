package org.cs.snakefx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class GameTest {

    // where the head of a new snake is
    private static final int X = 14;
    private static final int Y = 11;

    private final Game game = new Game(ArrowMode.TWO_ARROWS, new Random(1));

    private void steps(int count) {
        for (int i = 0; i < count; i++) {
            game.step();
        }
    }

    @Test
    void newSnakeLooksLeft() {
        assertEquals(Cell.SNAKE_HEAD_L, game.cellAt(X, Y));
        assertEquals(Cell.SNAKE_BODY_H, game.cellAt(X + 1, Y));
        assertEquals(Cell.SNAKE_BODY_H, game.cellAt(X + 2, Y));
        assertEquals(Cell.SNAKE_TAIL_L, game.cellAt(X + 3, Y));
        assertEquals(4, game.length());
    }

    @Test
    void stepMovesWholeSnake() {
        game.step();
        assertEquals(Cell.SNAKE_HEAD_L, game.cellAt(X - 1, Y));
        assertEquals(Cell.SNAKE_BODY_H, game.cellAt(X, Y));
        assertEquals(Cell.SNAKE_TAIL_L, game.cellAt(X + 2, Y));
        assertNull(game.cellAt(X + 3, Y));
        assertEquals(4, game.length());
        assertEquals(1, game.steps());
    }

    @Test
    void everyTenthStepGivesPointAndGrowth() {
        steps(10);
        assertEquals(1, game.score());
        assertEquals(4, game.length());
        game.step();
        assertEquals(5, game.length());
    }

    @Test
    void twoArrowsTurnRelativeToDirection() {
        game.pressArrow(Direction.LEFT);
        game.step();
        assertEquals(Cell.SNAKE_BODY_RD, game.cellAt(X, Y));
        assertEquals(Cell.SNAKE_HEAD_D, game.cellAt(X, Y + 1));
        game.pressArrow(Direction.UP);
        game.step();
        assertEquals(Cell.SNAKE_HEAD_D, game.cellAt(X, Y + 2));
    }

    @Test
    void fourArrowsIgnoreReverse() {
        game.setArrowMode(ArrowMode.FOUR_ARROWS);
        game.pressArrow(Direction.RIGHT);
        game.step();
        assertEquals(Cell.SNAKE_HEAD_L, game.cellAt(X - 1, Y));
        game.pressArrow(Direction.UP);
        game.step();
        assertEquals(Cell.SNAKE_HEAD_U, game.cellAt(X - 1, Y - 1));
        assertEquals(Cell.SNAKE_BODY_RU, game.cellAt(X - 1, Y));
    }

    @ParameterizedTest
    @CsvSource({
        "LEFT,DOWN,SNAKE_BODY_RD", "RIGHT,UP,SNAKE_BODY_LU", "UP,LEFT,SNAKE_BODY_LD", "DOWN,RIGHT,SNAKE_BODY_RU",
        "LEFT,UP,SNAKE_BODY_RU", "RIGHT,DOWN,SNAKE_BODY_LD", "UP,RIGHT,SNAKE_BODY_RD", "DOWN,LEFT,SNAKE_BODY_LU"
    })
    void cornersMatchOriginalGame(Direction in, Direction out, Cell expected) {
        assertEquals(expected, Cell.body(in, out));
    }

    @ParameterizedTest
    @CsvSource({"SILVER,10,0,5", "GOLD,100,0,14", "LIFE,0,1,4"})
    void itemsGiveBonuses(Cell item, int score, int lives, int length) {
        // nine steps in total: no points for walking yet
        game.putCell(X - 1, Y, item);
        game.step();
        assertEquals(score, game.score());
        assertEquals(lives, game.lives());
        steps(8);
        assertEquals(Math.min(length, 12), game.length());
    }

    @Test
    void skullKillsWithoutLives() {
        game.putCell(X - 1, Y, Cell.DEATH);
        game.step();
        assertTrue(game.isOver());
        assertEquals(0, game.steps());
    }

    @Test
    void skullTakesExtraLife() {
        game.putCell(X - 1, Y, Cell.LIFE);
        game.putCell(X - 2, Y, Cell.DEATH);
        steps(2);
        assertFalse(game.isOver());
        assertEquals(0, game.lives());
        assertEquals(50, game.score());
    }

    @Test
    void borderKillsAndDeadSnakeIsShown() {
        steps(X);
        assertTrue(game.isOver());
        game.burySnake();
        assertEquals(Cell.DEAD_SNAKE_HEAD_L, game.cellAt(0, Y));
        assertEquals(Cell.DEAD_SNAKE_BODY_H, game.cellAt(1, Y));
    }

    @Test
    void snakeDiesWhenBitesItself() {
        game.putCell(X - 1, Y, Cell.GOLD);
        steps(5);
        for (int i = 0; i < 3; i++) {
            game.pressArrow(Direction.LEFT);
        }
        steps(3);
        assertTrue(game.isOver());
        game.burySnake();
        for (int x = 0; x < Game.WIDTH; x++) {
            for (int y = 0; y < Game.HEIGHT; y++) {
                Cell cell = game.cellAt(x, y);
                assertTrue(cell == null || cell.type != Cell.Type.SNAKE);
            }
        }
    }

    @Test
    void shortSnakeCanFollowItsTail() {
        for (int i = 0; i < 4; i++) {
            game.pressArrow(Direction.LEFT);
        }
        steps(4);
        assertFalse(game.isOver());
    }

    @Test
    void spawnNeverPutsSkullAheadOrDamagesSnake() {
        for (int i = 0; i < 20_000; i++) {
            game.spawnItem();
        }
        for (int x = 1; x < X; x++) {
            assertTrue(game.cellAt(x, Y) != Cell.DEATH);
        }
        assertEquals(Cell.SNAKE_HEAD_L, game.cellAt(X, Y));
        assertEquals(Cell.BORDER_LU, game.cellAt(0, 0));
    }

    @ParameterizedTest
    @EnumSource(Cell.class)
    void everyCellHasImage(Cell cell) {
        assertNotNull(Cell.class.getResource("/images/" + cell.imageName));
    }

    @Test
    void lastMoveTellsWhatHasChanged() {
        assertNull(game.lastMove());
        game.putCell(X, Y - 1, Cell.SILVER);
        game.pressArrow(Direction.RIGHT);
        game.step();
        Game.Move move = game.lastMove();
        assertEquals(new Game.Segment(new Game.Point(X, Y), Direction.UP), move.head());
        assertEquals(Cell.SNAKE_BODY_RU, move.neck());
        assertEquals(new Game.Segment(new Game.Point(X + 3, Y), Direction.LEFT), move.tail());
        assertEquals(Cell.SNAKE_BODY_H, move.tailCovers());
        assertEquals(Cell.SILVER, move.eaten());
    }

    @Test
    void tailStaysInLastMoveWhenSnakeGrows() {
        game.putCell(X - 1, Y, Cell.SILVER);
        steps(2);
        assertNull(game.lastMove().tail());
        assertNull(game.lastMove().tailCovers());
        assertNull(game.lastMove().eaten());
    }
}
