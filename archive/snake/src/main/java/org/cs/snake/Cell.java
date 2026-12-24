package org.cs.snake;

import java.awt.*;
import java.io.File;
import java.net.URL;
import java.util.Enumeration;
import java.util.Vector;

/**
 * Created by aad on 29.08.2016.
 */
class Cell {

    // CLASS PART

    public final static int BLANK_TYPE = 0,
            SNAKE_TYPE = 1,
            LIFE_TYPE = 2,
            DEATH_TYPE = 3,
            GOLD_TYPE = 4,
            SILVER_TYPE = 5,
            BORDER_TYPE = 6,
            DEAD_SNAKE_TYPE = 7,

    BLANK = 0,

    SNAKE_HEAD_R = 1,
            SNAKE_HEAD_L = 2,
            SNAKE_HEAD_U = 3,
            SNAKE_HEAD_D = 4,
            SNAKE_BODY_H = 5,
            SNAKE_BODY_V = 6,
            SNAKE_BODY_RU = 7,
            SNAKE_BODY_RD = 8,
            SNAKE_BODY_LU = 9,
            SNAKE_BODY_LD = 10,
            SNAKE_TAIL_R = 11,
            SNAKE_TAIL_L = 12,
            SNAKE_TAIL_U = 13,
            SNAKE_TAIL_D = 14,

    LIFE = 15,
            DEATH = 16,
            GOLD = 17,
            SILVER = 18,
            BORDER_R = 19,
            BORDER_L = 20,
            BORDER_U = 21,
            BORDER_D = 22,
            BORDER_LU = 23,
            BORDER_RU = 24,
            BORDER_RD = 25,
            BORDER_LD = 26,
            DEAD_SNAKE_HEAD_R = 27,
            DEAD_SNAKE_HEAD_L = 28,
            DEAD_SNAKE_HEAD_U = 29,
            DEAD_SNAKE_HEAD_D = 30,
            DEAD_SNAKE_BODY_H = 31,
            DEAD_SNAKE_BODY_V = 32,
            DEAD_SNAKE_BODY_RU = 33,
            DEAD_SNAKE_BODY_RD = 34,
            DEAD_SNAKE_BODY_LU = 35,
            DEAD_SNAKE_BODY_LD = 36,
            DEAD_SNAKE_TAIL_R = 37,
            DEAD_SNAKE_TAIL_L = 38,
            DEAD_SNAKE_TAIL_U = 39,
            DEAD_SNAKE_TAIL_D = 40;

    private static final String separator = "/"; // File.separator doesn't work with jars :(

    private static String imagesPath = ".";

    private static Vector cells;

    private static void addCell(int id, int type, String fileName) {
        URL url = Cell.class.getClassLoader().getResource(imagesPath + separator + fileName);
        Image image = Toolkit.getDefaultToolkit().getImage(url);
        cells.setElementAt(new Cell(image, type, id), id);
    }

    public static void initCells(String imagesPath, Component component) {
        Cell.imagesPath = imagesPath;
        cells = new Vector();
        cells.setSize(50);
        addCell(BLANK, BLANK_TYPE, "Blank.gif");
        addCell(SNAKE_HEAD_R, SNAKE_TYPE, "SnakeHead_r.gif");
        addCell(SNAKE_HEAD_L, SNAKE_TYPE, "SnakeHead_l.gif");
        addCell(SNAKE_HEAD_U, SNAKE_TYPE, "SnakeHead_u.gif");
        addCell(SNAKE_HEAD_D, SNAKE_TYPE, "SnakeHead_d.gif");
        addCell(SNAKE_BODY_H, SNAKE_TYPE, "SnakeBody_h.gif");
        addCell(SNAKE_BODY_V, SNAKE_TYPE, "SnakeBody_v.gif");
        addCell(SNAKE_BODY_RU, SNAKE_TYPE, "SnakeBody_ru.gif");
        addCell(SNAKE_BODY_RD, SNAKE_TYPE, "SnakeBody_rd.gif");
        addCell(SNAKE_BODY_LU, SNAKE_TYPE, "SnakeBody_lu.gif");
        addCell(SNAKE_BODY_LD, SNAKE_TYPE, "SnakeBody_ld.gif");
        addCell(SNAKE_TAIL_R, SNAKE_TYPE, "SnakeTail_r.gif");
        addCell(SNAKE_TAIL_L, SNAKE_TYPE, "SnakeTail_l.gif");
        addCell(SNAKE_TAIL_U, SNAKE_TYPE, "SnakeTail_u.gif");
        addCell(SNAKE_TAIL_D, SNAKE_TYPE, "SnakeTail_d.gif");
        addCell(LIFE, LIFE_TYPE, "Life.gif");
        addCell(DEATH, DEATH_TYPE, "Death.gif");
        addCell(GOLD, GOLD_TYPE, "Gold.gif");
        addCell(SILVER, SILVER_TYPE, "Silver.gif");
        addCell(BORDER_R, BORDER_TYPE, "Border_r.gif");
        addCell(BORDER_L, BORDER_TYPE, "Border_l.gif");
        addCell(BORDER_U, BORDER_TYPE, "Border_u.gif");
        addCell(BORDER_D, BORDER_TYPE, "Border_d.gif");
        addCell(BORDER_LU, BORDER_TYPE, "Border_lu.gif");
        addCell(BORDER_RU, BORDER_TYPE, "Border_ru.gif");
        addCell(BORDER_RD, BORDER_TYPE, "Border_rd.gif");
        addCell(BORDER_LD, BORDER_TYPE, "Border_ld.gif");
        addCell(DEAD_SNAKE_HEAD_R, DEAD_SNAKE_TYPE, "DeadSnakeHead_r.gif");
        addCell(DEAD_SNAKE_HEAD_L, DEAD_SNAKE_TYPE, "DeadSnakeHead_l.gif");
        addCell(DEAD_SNAKE_HEAD_U, DEAD_SNAKE_TYPE, "DeadSnakeHead_u.gif");
        addCell(DEAD_SNAKE_HEAD_D, DEAD_SNAKE_TYPE, "DeadSnakeHead_d.gif");
        addCell(DEAD_SNAKE_BODY_H, DEAD_SNAKE_TYPE, "DeadSnakeBody_h.gif");
        addCell(DEAD_SNAKE_BODY_V, DEAD_SNAKE_TYPE, "DeadSnakeBody_v.gif");
        addCell(DEAD_SNAKE_BODY_RU, DEAD_SNAKE_TYPE, "DeadSnakeBody_ru.gif");
        addCell(DEAD_SNAKE_BODY_RD, DEAD_SNAKE_TYPE, "DeadSnakeBody_rd.gif");
        addCell(DEAD_SNAKE_BODY_LU, DEAD_SNAKE_TYPE, "DeadSnakeBody_lu.gif");
        addCell(DEAD_SNAKE_BODY_LD, DEAD_SNAKE_TYPE, "DeadSnakeBody_ld.gif");
        addCell(DEAD_SNAKE_TAIL_R, DEAD_SNAKE_TYPE, "DeadSnakeTail_r.gif");
        addCell(DEAD_SNAKE_TAIL_L, DEAD_SNAKE_TYPE, "DeadSnakeTail_l.gif");
        addCell(DEAD_SNAKE_TAIL_U, DEAD_SNAKE_TYPE, "DeadSnakeTail_u.gif");
        addCell(DEAD_SNAKE_TAIL_D, DEAD_SNAKE_TYPE, "DeadSnakeTail_d.gif");
        MediaTracker mediaTracker = new MediaTracker(component);
        for (Enumeration e = cells.elements(); e.hasMoreElements(); ) {
            Cell cell = (Cell) e.nextElement();
            if (cell == null) {
                continue;
            }
            mediaTracker.addImage(cell.image, 0);
        }
        try {
            mediaTracker.waitForAll();
        } catch (InterruptedException e) {
            System.err.println("image load interrupted.");
            System.exit(1);
        }
        if (mediaTracker.isErrorAny()) {
            System.err.println("image load error.");
            System.exit(1);
        }
    }

    public static Cell get(int id) {
        return (Cell) cells.elementAt(id);
    }

    // OBJECT PART

    public Image image;
    public int type, id;

    Cell(Image image, int type, int id) {
        this.image = image;
        this.type = type;
        this.id = id;
    }

} // class Cell
