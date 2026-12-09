package io.github.mex040708afk.bitabit;

/** Cuánto reducir una imagen al decodificarla, para no cargar en memoria más píxeles de los que se pintan. */
final class CoverSizing {

    private CoverSizing() {
    }

    /**
     * La mayor potencia de dos con la que la imagen sigue siendo, al menos, del tamaño pedido
     * en sus dos lados (el {@code inSampleSize} de BitmapFactory).
     */
    static int sampleSize(int width, int height, int targetWidth, int targetHeight) {
        if (width <= 0 || height <= 0 || targetWidth <= 0 || targetHeight <= 0) {
            return 1;
        }
        int sample = 1;
        while (width / (sample * 2) >= targetWidth && height / (sample * 2) >= targetHeight) {
            sample *= 2;
        }
        return sample;
    }
}
