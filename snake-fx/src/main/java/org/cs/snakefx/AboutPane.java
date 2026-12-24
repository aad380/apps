package org.cs.snakefx;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;

/** Shows the game manual. */
class AboutPane extends BorderPane {

    AboutPane(Runnable onDone) {
        TextArea text = new TextArea(loadManual());
        text.setEditable(false);
        text.setStyle("-fx-font-family: monospace;");
        Button done = new Button("Done");
        done.setOnAction(e -> onDone.run());
        setCenter(text);
        setBottom(done);
        setAlignment(done, Pos.CENTER);
        setMargin(done, new Insets(6));
    }

    private static String loadManual() {
        try (InputStream in = AboutPane.class.getResourceAsStream("/readme.txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
