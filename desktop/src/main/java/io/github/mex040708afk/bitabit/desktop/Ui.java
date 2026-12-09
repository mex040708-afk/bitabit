package io.github.mex040708afk.bitabit.desktop;

import javafx.scene.Node;

/** Ayudantes de los átomos de estilo de {@code bitabit.css} (ADR-027). */
final class Ui {
    private static final String UNNAMED = "unnamed";

    private Ui() {
    }

    /** Pone o quita la cursiva de «sin nombre»; las celdas se reutilizan, así que también se quita. */
    static void unnamed(Node node, boolean unnamed) {
        if (unnamed) {
            if (!node.getStyleClass().contains(UNNAMED)) {
                node.getStyleClass().add(UNNAMED);
            }
        } else {
            node.getStyleClass().remove(UNNAMED);
        }
    }
}
