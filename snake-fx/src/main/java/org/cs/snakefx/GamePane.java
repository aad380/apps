package org.cs.snakefx;

import java.util.Random;
import java.util.stream.IntStream;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

/** The game screen: buttons, field and status line. Drives the {@link Game}. */
class GamePane extends BorderPane {

    private static final int MAX_LEVEL = 10;
    private static final long MILLIS = 1_000_000L;
    private static final long DEATH_DELAY = 1000 * MILLIS;
    private static final int MAX_SPAWN_DELAY_MS = 8000;

    private enum State { READY, RUNNING, PAUSED, DYING, OVER }

    private final Random random = new Random();
    private final FieldView fieldView = new FieldView();

    private final Button goButton = button("Go", this::go);
    private final Button pauseButton = button("Pause", this::pause);
    private final Button restartButton = button("Restart", this::restart);
    private final Button aboutButton;
    private final ChoiceBox<Integer> levelChoice = new ChoiceBox<>();
    private final ChoiceBox<ArrowMode> arrowModeChoice = new ChoiceBox<>();

    private final Label hiscoreLabel = valueLabel();
    private final Label scoreLabel = valueLabel();
    private final Label livesLabel = valueLabel();
    private final Label lengthLabel = valueLabel();
    private final Label stepsLabel = valueLabel();

    private final AnimationTimer timer = new AnimationTimer() {
        @Override
        public void handle(long now) {
            tick(System.nanoTime());
        }
    };

    private Game game;
    private State state;
    private int hiscore;
    // System.nanoTime() of the upcoming events
    private long nextStep;
    /** Time between the last step and the next one. */
    private long stepDuration;
    /** How much of the last step is already shown, from 0 to 1. */
    private double progress;
    private long nextSpawn;
    private long burial;

    GamePane(Runnable onAbout) {
        aboutButton = button("About", onAbout);

        levelChoice.getItems().setAll(IntStream.rangeClosed(1, MAX_LEVEL).boxed().toList());
        levelChoice.setValue(1);
        levelChoice.setFocusTraversable(false);
        arrowModeChoice.getItems().setAll(ArrowMode.values());
        arrowModeChoice.setValue(ArrowMode.TWO_ARROWS);
        arrowModeChoice.setFocusTraversable(false);
        arrowModeChoice.setOnAction(e -> game.setArrowMode(arrowModeChoice.getValue()));

        HBox buttons = new HBox(6, goButton, pauseButton, restartButton, aboutButton,
                button("Quit", Platform::exit),
                new Label(" Level:"), levelChoice,
                new Label(" Key mode:"), arrowModeChoice);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(6));

        HBox status = new HBox(6,
                new Label("hiscore:"), hiscoreLabel,
                new Label("score:"), scoreLabel,
                new Label("lives:"), livesLabel,
                new Label("length:"), lengthLabel,
                new Label("steps:"), stepsLabel);
        status.setPadding(new Insets(6));

        setTop(buttons);
        setCenter(new StackPane(fieldView));
        setBottom(status);

        // Filters see the keys before the focused control does, so space and
        // arrows always control the game and never the buttons.
        addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        addEventFilter(KeyEvent.KEY_TYPED, this::onKeyTyped);

        newGame();
    }

    private static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setOnAction(e -> action.run());
        button.setFocusTraversable(false);
        return button;
    }

    private static Label valueLabel() {
        Label label = new Label("0");
        label.setTextFill(Color.RED);
        label.setMinWidth(45);
        return label;
    }

    private void onKeyPressed(KeyEvent event) {
        if (event.isShortcutDown()) {
            return;
        }
        switch (event.getCode()) {
            case LEFT, KP_LEFT -> game.pressArrow(Direction.LEFT);
            case RIGHT, KP_RIGHT -> game.pressArrow(Direction.RIGHT);
            case UP, KP_UP -> game.pressArrow(Direction.UP);
            case DOWN, KP_DOWN -> game.pressArrow(Direction.DOWN);
            case SPACE -> goPauseOrRestart();
            default -> {
                return;
            }
        }
        event.consume();
    }

    private void onKeyTyped(KeyEvent event) {
        if (event.isShortcutDown()) {
            return;
        }
        switch (event.getCharacter()) {
            case "j" -> game.pressArrow(Direction.LEFT);
            case "k" -> game.pressArrow(Direction.RIGHT);
            case "a" -> game.pressArrow(Direction.UP);
            case "z" -> game.pressArrow(Direction.DOWN);
            case "+" -> changeLevel(1);
            case "-" -> changeLevel(-1);
            case "g" -> goButton.fire();
            case "p" -> pauseButton.fire();
            case "r" -> restartButton.fire();
            case "q" -> Platform.exit();
            default -> {
                return;
            }
        }
        event.consume();
    }

    private void goPauseOrRestart() {
        switch (state) {
            case READY, PAUSED -> go();
            case RUNNING -> pause();
            case OVER -> restart();
            case DYING -> { }
        }
    }

    private void changeLevel(int delta) {
        int level = levelChoice.getValue() + delta;
        if (level >= 1 && level <= MAX_LEVEL) {
            levelChoice.setValue(level);
        }
    }

    private void go() {
        long now = System.nanoTime();
        // after a pause the snake goes on from where it has stopped
        stepDuration = stepDelay();
        nextStep = now + Math.round((1 - progress) * stepDuration);
        nextSpawn = now + spawnDelay();
        setState(State.RUNNING);
        timer.start();
    }

    private void pause() {
        timer.stop();
        setState(State.PAUSED);
    }

    private void restart() {
        hiscore = Math.max(hiscore, game.score());
        newGame();
    }

    private void newGame() {
        game = new Game(arrowModeChoice.getValue(), random);
        progress = 0;
        setState(State.READY);
        refresh();
    }

    private void tick(long now) {
        if (state == State.DYING) {
            if (now - burial >= 0) {
                timer.stop();
                game.burySnake();
                setState(State.OVER);
                refresh();
            } else {
                draw(now);
            }
            return;
        }
        boolean changed = false;
        if (now - nextSpawn >= 0) {
            game.spawnItem();
            nextSpawn = now + spawnDelay();
            changed = true;
        }
        if (now - nextStep >= 0) {
            game.step();
            // Count from the planned time so that frame rounding does not slow
            // the snake down, but don't rush to catch up after a long freeze.
            stepDuration = stepDelay();
            nextStep = Math.max(nextStep + stepDuration, now);
            changed = true;
            if (game.isOver()) {
                burial = now + DEATH_DELAY;
                setState(State.DYING);
            }
        }
        if (changed) {
            refreshStatus();
        }
        draw(now);
    }

    /** Draws the snake on its way between the last step and the next one. */
    private void draw(long now) {
        progress = Math.min(1, Math.max(0, 1 - (double) (nextStep - now) / stepDuration));
        fieldView.draw(game, progress);
    }

    private long stepDelay() {
        return (MAX_LEVEL + 1 - levelChoice.getValue()) * 25 * MILLIS;
    }

    private long spawnDelay() {
        return random.nextInt(MAX_SPAWN_DELAY_MS) * MILLIS;
    }

    private void setState(State state) {
        this.state = state;
        goButton.setDisable(state != State.READY && state != State.PAUSED);
        pauseButton.setDisable(state != State.RUNNING);
        restartButton.setDisable(state != State.PAUSED && state != State.OVER);
        aboutButton.setDisable(state != State.READY && state != State.PAUSED);
    }

    private void refresh() {
        fieldView.draw(game, progress);
        refreshStatus();
    }

    private void refreshStatus() {
        hiscoreLabel.setText(Integer.toString(hiscore));
        scoreLabel.setText(Integer.toString(game.score()));
        livesLabel.setText(Integer.toString(game.lives()));
        lengthLabel.setText(Integer.toString(game.length()));
        stepsLabel.setText(Integer.toString(game.steps()));
    }
}
