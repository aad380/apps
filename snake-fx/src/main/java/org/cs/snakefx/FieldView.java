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

    void draw(Game game) {
        GraphicsContext g = getGraphicsContext2D();
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setFill(BACKGROUND);
        g.fillRect(FRAME, FRAME, getWidth() - FRAME * 2, getHeight() - FRAME * 2);
        for (int x = 0; x < Game.WIDTH; x++) {
            for (int y = 0; y < Game.HEIGHT; y++) {
                Cell cell = game.cellAt(x, y);
                if (cell != null) {
                    g.drawImage(images.get(cell), FRAME + x * CELL_SIZE, FRAME + y * CELL_SIZE);
                }
            }
        }
    }
}
