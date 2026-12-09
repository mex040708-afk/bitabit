package io.github.mex040708afk.bitabit.desktop;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Un campo con su etiqueta encima (molécula, ADR-027). */
final class LabeledField extends VBox {
    LabeledField(String label, Node field) {
        super(10, new Label(label), field);
    }
}
