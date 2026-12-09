package io.github.mex040708afk.bitabit;

import android.content.res.ColorStateList;
import android.widget.TextView;

/** Pinta nombres del catálogo, con «Sin nombre» en el color secundario cuando vienen vacíos. */
final class NameViews {

    private NameViews() {
    }

    /** @param normal el color del texto cuando hay nombre, tal como lo deja el estilo de la vista */
    static void bind(TextView view, String name, ColorStateList normal) {
        if (CatalogText.isUnnamed(name)) {
            view.setText(R.string.unnamed);
            view.setTextColor(view.getContext().getColor(R.color.bb_text_muted));
        } else {
            view.setText(name);
            view.setTextColor(normal);
        }
    }
}
