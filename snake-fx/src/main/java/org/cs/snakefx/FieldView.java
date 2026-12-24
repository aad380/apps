package org.cs.snakefx;

import java.util.EnumMap;
import java.util.Map;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/** Draws the game field. */
class FieldView extends Canvas {

    private static final int CELL_SIZE = 16;
    private static final int FRAME = 2;
    private static final Color BACKGROUND = Color.rgb(0x20, 0x00, 0x80);

    private final Map<Cell, Image> images = new EnumMap<>(Cell.class);

    FieldView() {
        super(Game.WIDTH * CELL_SIZE + FRAME * 2, Game.HEIGHT * CELL_SIZE + FRAME * 2);
        for (Cell cell : Cell.values()) {
            images.put(cell, loadImage("/images/" + cell.imageName));
        }
        // keep the pixel art crisp on HiDPI screens
        getGraphicsContext2D().setImageSmoothing(false);
    }

    private static Image loadImage(String path) {
        Image image = new Image(FieldView.class.getResource(path).toExternalForm());
        if (image.isError()) {
            throw new IllegalStateException("Cannot load " + path, image.getException());
        }
        return image;
    }

    /**
     * Draws the field.
     *
     * @param progress how much of the last step to show: from 0, when the snake
     *     is still where it was before the step, to 1, when the step is complete
     */
    void draw(Game game, double progress) {
        GraphicsContext g = getGraphicsContext2D();
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setFill(BACKGROUND);
        g.fillRect(FRAME, FRAME, getWidth() - FRAME * 2, getHeight() - FRAME * 2);
        // whole pixels only, otherwise the pixel art gets distorted
        int shift = (int) Math.round(progress * CELL_SIZE);
        Game.Move move = shift < CELL_SIZE ? game.lastMove() : null;
        for (int x = 0; x < Game.WIDTH; x++) {
            for (int y = 0; y < Game.HEIGHT; y++) {
                Cell cell = game.cellAt(x, y);
                if (cell != null && !isMoving(move, new Game.Point(x, y))) {
                    drawShifted(cell, new Game.Point(x, y), Direction.RIGHT, 0);
                }
            }
        }
        if (move != null) {
            drawMove(move, shift);
        }
    }

    /** Whether the cell takes part in the move, so {@link #drawMove} draws it. */
    private static boolean isMoving(Game.Move move, Game.Point point) {
        if (move == null) {
            return false;
        }
        Game.Segment head = move.head();
        Game.Segment tail = move.tail();
        return point.equals(head.point())
                || point.equals(head.point().move(head.direction()))
                || tail != null && point.equals(tail.point().move(tail.direction()));
    }

    /**
     * Slides the head and the tail. Whatever they pass over is cut off along
     * their edge, so that it does not show through the transparent pixels.
     * Corners stay whole: a cut one would come apart from the rest of the snake.
     */
    private void drawMove(Game.Move move, int shift) {
        Game.Point headFrom = move.head().point();
        Direction headDirection = move.head().direction();
        Game.Point headTo = headFrom.move(headDirection);
        if (move.tail() != null) {
            Game.Point tailFrom = move.tail().point();
            Direction tailDirection = move.tail().direction();
            Game.Point tailTo = tailFrom.move(tailDirection);
            drawAhead(move.tailCovers(), tailTo, tailDirection, isCorner(move.tailCovers()) ? 0 : shift);
            drawShifted(Cell.tail(tailDirection), tailFrom, tailDirection, shift);
            if (!headTo.equals(tailTo)) {
                drawAhead(move.eaten(), headTo, headDirection, shift);
            }
        } else {
            drawAhead(move.eaten(), headTo, headDirection, shift);
        }
        // the neck grows out from behind the head
        drawAhead(move.neck(), headFrom, headDirection.opposite(),
                isCorner(move.neck()) ? 0 : CELL_SIZE - shift);
        drawShifted(Cell.head(headDirection), headFrom, headDirection, shift);
    }

    private static boolean isCorner(Cell body) {
        return body != Cell.SNAKE_BODY_H && body != Cell.SNAKE_BODY_V;
    }

    private void drawShifted(Cell cell, Game.Point point, Direction direction, int shift) {
        getGraphicsContext2D().drawImage(images.get(cell),
                FRAME + point.x() * CELL_SIZE + direction.dx * shift,
                FRAME + point.y() * CELL_SIZE + direction.dy * shift);
    }

    /** Draws a cell without its first {@code cut} pixels, counting in the direction. */
    private void drawAhead(Cell cell, Game.Point point, Direction direction, int cut) {
        if (cell == null || cut == CELL_SIZE) {
            return;
        }
        int x = Math.max(direction.dx, 0) * cut;
        int y = Math.max(direction.dy, 0) * cut;
        int width = CELL_SIZE - Math.abs(direction.dx) * cut;
        int height = CELL_SIZE - Math.abs(direction.dy) * cut;
        getGraphicsContext2D().drawImage(images.get(cell), x, y, width, height,
                FRAME + point.x() * CELL_SIZE + x, FRAME + point.y() * CELL_SIZE + y, width, height);
    }
}
