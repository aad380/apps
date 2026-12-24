package org.cs.snakefx;

/** Everything that can occupy a cell of the field. An empty cell is {@code null}. */
enum Cell {
    SNAKE_HEAD_R(Type.SNAKE, "SnakeHead_r.gif"),
    SNAKE_HEAD_L(Type.SNAKE, "SnakeHead_l.gif"),
    SNAKE_HEAD_U(Type.SNAKE, "SnakeHead_u.gif"),
    SNAKE_HEAD_D(Type.SNAKE, "SnakeHead_d.gif"),
    SNAKE_BODY_H(Type.SNAKE, "SnakeBody_h.gif"),
    SNAKE_BODY_V(Type.SNAKE, "SnakeBody_v.gif"),
    SNAKE_BODY_RU(Type.SNAKE, "SnakeBody_ru.gif"),
    SNAKE_BODY_RD(Type.SNAKE, "SnakeBody_rd.gif"),
    SNAKE_BODY_LU(Type.SNAKE, "SnakeBody_lu.gif"),
    SNAKE_BODY_LD(Type.SNAKE, "SnakeBody_ld.gif"),
    SNAKE_TAIL_R(Type.SNAKE, "SnakeTail_r.gif"),
    SNAKE_TAIL_L(Type.SNAKE, "SnakeTail_l.gif"),
    SNAKE_TAIL_U(Type.SNAKE, "SnakeTail_u.gif"),
    SNAKE_TAIL_D(Type.SNAKE, "SnakeTail_d.gif"),

    DEAD_SNAKE_HEAD_R(Type.DEAD_SNAKE, "DeadSnakeHead_r.gif"),
    DEAD_SNAKE_HEAD_L(Type.DEAD_SNAKE, "DeadSnakeHead_l.gif"),
    DEAD_SNAKE_HEAD_U(Type.DEAD_SNAKE, "DeadSnakeHead_u.gif"),
    DEAD_SNAKE_HEAD_D(Type.DEAD_SNAKE, "DeadSnakeHead_d.gif"),
    DEAD_SNAKE_BODY_H(Type.DEAD_SNAKE, "DeadSnakeBody_h.gif"),
    DEAD_SNAKE_BODY_V(Type.DEAD_SNAKE, "DeadSnakeBody_v.gif"),
    DEAD_SNAKE_BODY_RU(Type.DEAD_SNAKE, "DeadSnakeBody_ru.gif"),
    DEAD_SNAKE_BODY_RD(Type.DEAD_SNAKE, "DeadSnakeBody_rd.gif"),
    DEAD_SNAKE_BODY_LU(Type.DEAD_SNAKE, "DeadSnakeBody_lu.gif"),
    DEAD_SNAKE_BODY_LD(Type.DEAD_SNAKE, "DeadSnakeBody_ld.gif"),
    DEAD_SNAKE_TAIL_R(Type.DEAD_SNAKE, "DeadSnakeTail_r.gif"),
    DEAD_SNAKE_TAIL_L(Type.DEAD_SNAKE, "DeadSnakeTail_l.gif"),
    DEAD_SNAKE_TAIL_U(Type.DEAD_SNAKE, "DeadSnakeTail_u.gif"),
    DEAD_SNAKE_TAIL_D(Type.DEAD_SNAKE, "DeadSnakeTail_d.gif"),

    LIFE(Type.LIFE, "Life.gif"),
    DEATH(Type.DEATH, "Death.gif"),
    GOLD(Type.GOLD, "Gold.gif"),
    SILVER(Type.SILVER, "Silver.gif"),

    BORDER_R(Type.BORDER, "Border_r.gif"),
    BORDER_L(Type.BORDER, "Border_l.gif"),
    BORDER_U(Type.BORDER, "Border_u.gif"),
    BORDER_D(Type.BORDER, "Border_d.gif"),
    BORDER_LU(Type.BORDER, "Border_lu.gif"),
    BORDER_RU(Type.BORDER, "Border_ru.gif"),
    BORDER_RD(Type.BORDER, "Border_rd.gif"),
    BORDER_LD(Type.BORDER, "Border_ld.gif");

    enum Type { SNAKE, DEAD_SNAKE, LIFE, DEATH, GOLD, SILVER, BORDER }

    final Type type;
    final String imageName;

    Cell(Type type, String imageName) {
        this.type = type;
        this.imageName = imageName;
    }

    static Cell head(Direction direction) {
        return switch (direction) {
            case UP -> SNAKE_HEAD_U;
            case RIGHT -> SNAKE_HEAD_R;
            case DOWN -> SNAKE_HEAD_D;
            case LEFT -> SNAKE_HEAD_L;
        };
    }

    static Cell tail(Direction direction) {
        return switch (direction) {
            case UP -> SNAKE_TAIL_U;
            case RIGHT -> SNAKE_TAIL_R;
            case DOWN -> SNAKE_TAIL_D;
            case LEFT -> SNAKE_TAIL_L;
        };
    }

    /** Body segment entered while moving in one direction and left in another. */
    static Cell body(Direction in, Direction out) {
        if (in == out) {
            return in.dx != 0 ? SNAKE_BODY_H : SNAKE_BODY_V;
        }
        // a corner is named after the two sides it connects
        Direction from = in.opposite();
        boolean right = from == Direction.RIGHT || out == Direction.RIGHT;
        boolean up = from == Direction.UP || out == Direction.UP;
        if (right) {
            return up ? SNAKE_BODY_RU : SNAKE_BODY_RD;
        }
        return up ? SNAKE_BODY_LU : SNAKE_BODY_LD;
    }

    /** The dead counterpart of a snake cell. */
    Cell dead() {
        return type == Type.SNAKE ? valueOf("DEAD_" + name()) : this;
    }
}
