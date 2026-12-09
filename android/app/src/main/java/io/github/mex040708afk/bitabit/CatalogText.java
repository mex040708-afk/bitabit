package io.github.mex040708afk.bitabit;

import java.util.Locale;
import java.util.Optional;

/** Los textos del catálogo que no dependen de recursos: duraciones, números de pista y nombres vacíos. */
final class CatalogText {

    private CatalogText() {
    }

    /**
     * Hay artistas y álbumes con el nombre vacío (etiquetas sin rellenar): la interfaz los
     * pinta como «Sin nombre».
     */
    static boolean isUnnamed(String name) {
        return name == null || name.trim().isEmpty();
    }

    /** {@code m:ss}, o {@code h:mm:ss} desde la hora. Las duraciones negativas cuentan como cero. */
    static String duration(long ms) {
        long totalSeconds = Math.max(0, ms) / 1000;
        long hours = totalSeconds / 3600;
        long minutes = totalSeconds % 3600 / 60;
        long seconds = totalSeconds % 60;
        if (hours > 0) {
            return String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format(Locale.ROOT, "%d:%02d", minutes, seconds);
    }

    /** El número que se enseña en la lista: el de la etiqueta o, si falta, la posición (desde 1). */
    static int trackNumber(Optional<Integer> tagged, int index) {
        return tagged.filter(n -> n > 0).orElse(index + 1);
    }
}
