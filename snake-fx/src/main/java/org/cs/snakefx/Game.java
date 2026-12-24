package org.cs.snakefx;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;
import java.util.random.RandomGenerator;

/**
 * Rules and state of a single game. Knows nothing about time or UI: the caller
 * decides when to {@link #step()} and when to {@link #spawnItem()}.
 */
class Game {

    static final int WIDTH = 32;
    static final int HEIGHT = 22;
    static final int START_LENGTH = 4;

    private static final int KEY_QUEUE_SIZE = 16;

    record Point(int x, int y) {
        Point move(Direction direction) {
            return new Point(x + direction.dx, y + direction.dy);
        }
    }

    /** A piece of the snake and the direction to the next piece, towards the head. */
    record Segment(Point point, Direction direction) {
    }

    /**
     * What the last step has changed; lets the view animate it.
     *
     * @param head where the head was and where it went
     * @param neck the body piece that has replaced the head
     * @param tail where the tail was and where it went, or {@code null} if it stayed
     * @param tailCovers the body piece that the tail has replaced, or {@code null}
     * @param eaten what the head has replaced, or {@code null}
     */
    record Move(Segment head, Cell neck, Segment tail, Cell tailCovers, Cell eaten) {
    }

    private final RandomGenerator random;
    private final Cell[][] cells = new Cell[WIDTH][HEIGHT];
    /** All pieces except the head; the tail goes first. */
    private final Deque<Segment> body = new ArrayDeque<>();
    private final Queue<Direction> keys = new ArrayDeque<>();

    private Point head;
    private Direction direction = Direction.LEFT;
    private ArrowMode arrowMode;
    /** How many of the next steps make the snake longer. */
    private int growth;
    private int score;
    private int lives;
    private int steps;
    private boolean over;
    private Move lastMove;

    Game(ArrowMode arrowMode, RandomGenerator random) {
        this.arrowMode = arrowMode;
        this.random = random;
        placeBorder();
        placeSnake();
    }

    private void placeBorder() {
        for (int x = 1; x < WIDTH - 1; x++) {
            cells[x][0] = Cell.BORDER_U;
            cells[x][HEIGHT - 1] = Cell.BORDER_D;
        }
        for (int y = 1; y < HEIGHT - 1; y++) {
            cells[0][y] = Cell.BORDER_L;
            cells[WIDTH - 1][y] = Cell.BORDER_R;
        }
        cells[0][0] = Cell.BORDER_LU;
        cells[WIDTH - 1][0] = Cell.BORDER_RU;
        cells[0][HEIGHT - 1] = Cell.BORDER_LD;
        cells[WIDTH - 1][HEIGHT - 1] = Cell.BORDER_RD;
    }

    private void placeSnake() {
        head = new Point((WIDTH - START_LENGTH) / 2, HEIGHT / 2);
        setCell(head, Cell.head(direction));
        for (int x = head.x + START_LENGTH - 1; x > head.x; x--) {
            Point point = new Point(x, head.y);
            body.addLast(new Segment(point, direction));
            setCell(point, Cell.body(direction, direction));
        }
        setCell(body.getFirst().point, Cell.tail(direction));
    }

    /** Remembers a pressed arrow. Each step uses up one key. */
    void pressArrow(Direction key) {
        if (keys.size() < KEY_QUEUE_SIZE) {
            keys.add(key);
        }
    }

    void setArrowMode(ArrowMode arrowMode) {
        this.arrowMode = arrowMode;
    }

    void step() {
        if (over) {
            return;
        }
        Segment oldTail = growth > 0 ? null : body.getFirst();
        Cell tailCovers = moveTail();
        Cell eaten = moveHead();
        Segment neck = body.getLast();
        lastMove = new Move(neck, cellAt(neck.point.x, neck.point.y), oldTail, tailCovers, eaten);
        if (eaten != null) {
            eat(eaten);
        }
        if (over) {
            return;
        }
        steps++;
        if (steps % 10 == 0) {
            growth++;
            score++;
        }
    }

    /** Returns the body piece the tail has replaced, or null if the tail stays. */
    private Cell moveTail() {
        if (growth > 0) {
            growth--;
            return null;
        }
        setCell(body.removeFirst().point, null);
        Segment tail = body.getFirst();
        Cell covered = cellAt(tail.point.x, tail.point.y);
        setCell(tail.point, Cell.tail(tail.direction));
        return covered;
    }

    /** Returns what was in the cell the head has moved to. */
    private Cell moveHead() {
        Direction previous = direction;
        Direction key = keys.poll();
        if (key != null) {
            direction = arrowMode.steer(direction, key);
        }
        body.addLast(new Segment(head, direction));
        setCell(head, Cell.body(previous, direction));
        head = head.move(direction);
        Cell eaten = cellAt(head.x, head.y);
        setCell(head, Cell.head(direction));
        return eaten;
    }

    private void eat(Cell cell) {
        switch (cell.type) {
            case SILVER -> {
                score += 10;
                growth += 1;
            }
            case GOLD -> {
                score += 100;
                growth += 10;
            }
            case LIFE -> lives++;
            case DEATH -> {
                if (lives == 0) {
                    over = true;
                } else {
                    lives--;
                    score += 50;
                    growth += 5;
                }
            }
            case SNAKE, DEAD_SNAKE, BORDER -> over = true;
        }
    }

    /** Tries to put a random item into a random cell; does nothing if the cell is taken. */
    void spawnItem() {
        int x = random.nextInt(WIDTH);
        int y = random.nextInt(HEIGHT);
        if (cellAt(x, y) != null) {
            return;
        }
        Cell item = randomItem();
        if (item == Cell.DEATH && isAhead(x, y)) {
            return;
        }
        cells[x][y] = item;
    }

    private Cell randomItem() {
        int chance = random.nextInt(1000);
        if (chance <= 500) {
            return Cell.SILVER;
        } else if (chance <= 850) {
            return Cell.DEATH;
        } else if (chance <= 940) {
            return Cell.LIFE;
        }
        return Cell.GOLD;
    }

    /** Whether the snake will hit the cell if it keeps going straight. */
    private boolean isAhead(int x, int y) {
        return switch (direction) {
            case LEFT -> head.y == y && head.x >= x;
            case RIGHT -> head.y == y && head.x <= x;
            case UP -> head.x == x && head.y >= y;
            case DOWN -> head.x == x && head.y <= y;
        };
    }

    /** Shows the snake as dead. */
    void burySnake() {
        for (Segment segment : body) {
            bury(segment.point);
        }
        bury(head);
    }

    private void bury(Point point) {
        setCell(point, cellAt(point.x, point.y).dead());
    }

    private void setCell(Point point, Cell cell) {
        cells[point.x][point.y] = cell;
    }

    /** For tests: puts an arbitrary item on the field. */
    void putCell(int x, int y, Cell cell) {
        cells[x][y] = cell;
    }

    Cell cellAt(int x, int y) {
        return cells[x][y];
    }

    /** The last step, or {@code null} if there were none. */
    Move lastMove() {
        return lastMove;
    }

    int length() {
        return body.size() + 1;
    }

    int score() {
        return score;
    }

    int lives() {
        return lives;
    }

    int steps() {
        return steps;
    }

    boolean isOver() {
        return over;
    }
}
