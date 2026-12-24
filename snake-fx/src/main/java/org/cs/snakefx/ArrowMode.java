package org.cs.snakefx;

/** How arrow keys steer the snake. */
enum ArrowMode {
    /** Left and right turn the snake relative to its current direction. */
    TWO_ARROWS("Two arrows"),
    /** Every arrow is an absolute direction. */
    FOUR_ARROWS("Four arrows");

    private final String title;

    ArrowMode(String title) {
        this.title = title;
    }

    /** Returns the new direction, or the current one if the key means nothing here. */
    Direction steer(Direction current, Direction key) {
        if (this == FOUR_ARROWS) {
            return key == current.opposite() ? current : key;
        }
        return switch (key) {
            case LEFT -> current.turnLeft();
            case RIGHT -> current.turnRight();
            default -> current;
        };
    }

    @Override
    public String toString() {
        return title;
    }
}
