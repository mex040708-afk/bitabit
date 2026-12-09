package io.github.mex040708afk.bitabit;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Log;
import android.widget.ImageView;
import io.github.mex040708afk.bitabit.core.BitabitClient;
import java.io.IOException;
import java.util.Optional;

/**
 * Carga carátulas en {@link ImageView}s sin librerías (ADR-023): las pide en el ejecutor de
 * {@link Services}, las decodifica reducidas y las guarda en una caché limitada en memoria.
 */
final class CoverLoader {

    /** Qué carátula pedir: la miniatura de 256 px (listas) o el original (cabecera de álbum). */
    enum Kind {
        THUMBNAIL("t"),
        ORIGINAL("o");

        private final String keyPart;

        Kind(String keyPart) {
            this.keyPart = keyPart;
        }
    }

    private final Services services;
    private final BoundedCache<String, Bitmap> cache;

    CoverLoader(Services services) {
        this.services = services;
        this.cache = new BoundedCache<>(Runtime.getRuntime().maxMemory() / 8, Bitmap::getByteCount);
    }

    /**
     * Pinta la carátula del álbum en {@code view}, o un cuadro con una nota mientras llega o si
     * no tiene. La vista guarda qué álbum espera, de modo que si se recicla para otra fila
     * antes de que llegue la imagen, esta se descarta.
     *
     * @param targetPx lado, en píxeles, al que reducir lo que se decodifique
     */
    void bind(ImageView view, long albumId, boolean hasCover, Kind kind, int targetPx) {
        String key = albumId + "/" + kind.keyPart;
        showPlaceholder(view);
        if (!hasCover) {
            view.setTag(null);
            return;
        }
        view.setTag(key);
        Optional<Bitmap> cached = cache.get(key);
        if (cached.isPresent()) {
            show(view, cached.get());
            return;
        }
        services.executor().execute(() -> fetch(view, key, albumId, kind, targetPx));
    }

    private void fetch(ImageView view, String key, long albumId, Kind kind, int targetPx) {
        if (!key.equals(view.getTag())) {
            return; // la fila se reutilizó o salió de pantalla antes de que le tocara
        }
        Optional<Services.ActiveSession> session = services.session();
        if (!session.isPresent()) {
            return;
        }
        try {
            BitabitClient client = session.get().client();
            Optional<byte[]> bytes = kind == Kind.THUMBNAIL
                    ? client.cover(albumId, BitabitClient.THUMBNAIL_SIZE)
                    : client.cover(albumId);
            if (!bytes.isPresent()) {
                return;
            }
            Bitmap bitmap = decode(bytes.get(), targetPx);
            if (bitmap == null) {
                Log.w(BitabitApp.TAG, "la carátula del álbum " + albumId + " no se pudo decodificar");
                return;
            }
            cache.put(key, bitmap);
            services.mainHandler().post(() -> {
                if (key.equals(view.getTag())) {
                    show(view, bitmap);
                }
            });
        } catch (IOException | RuntimeException e) {
            // Sin carátula se sigue viendo el cuadro: no merece interrumpir la lista.
            Log.w(BitabitApp.TAG, "no se pudo cargar la carátula del álbum " + albumId + ": " + e);
        }
    }

    private static Bitmap decode(byte[] bytes, int targetPx) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, bounds);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = CoverSizing.sampleSize(bounds.outWidth, bounds.outHeight, targetPx, targetPx);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
    }

    private static void showPlaceholder(ImageView view) {
        view.setScaleType(ImageView.ScaleType.CENTER);
        view.setImageResource(R.drawable.ic_music_note);
    }

    private static void show(ImageView view, Bitmap bitmap) {
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setImageBitmap(bitmap);
    }
}
