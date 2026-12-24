package org.cs.snakefx;

enum Direction {
    UP(0, -1),
    RIGHT(1, 0),
    DOWN(0, 1),
    LEFT(-1, 0);

    final int dx;
    final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    Direction turnRight() {
        return values()[(ordinal() + 1) % 4];
    }

    Direction opposite() {
        return values()[(ordinal() + 2) % 4];
    }

    Direction turnLeft() {
        return values()[(ordinal() + 3) % 4];
    }
}
