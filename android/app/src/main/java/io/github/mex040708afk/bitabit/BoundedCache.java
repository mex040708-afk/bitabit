package io.github.mex040708afk.bitabit;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.ToIntFunction;

/**
 * Caché que expulsa lo menos usado cuando se pasa de un tamaño total. Se mide con la función
 * que se le da (bytes de un Bitmap, por ejemplo), y es segura entre hilos. Existe en vez de
 * {@code android.util.LruCache} para poder probarla en la JVM, sin Android.
 */
final class BoundedCache<K, V> {

    private final long maxSize;
    private final ToIntFunction<V> sizeOf;
    private final LinkedHashMap<K, V> map = new LinkedHashMap<>(16, 0.75f, true);
    private long size;

    BoundedCache(long maxSize, ToIntFunction<V> sizeOf) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("el tamaño máximo tiene que ser positivo");
        }
        this.maxSize = maxSize;
        this.sizeOf = sizeOf;
    }

    synchronized Optional<V> get(K key) {
        return Optional.ofNullable(map.get(key));
    }

    /** Guarda el valor. Si por sí solo no cabe, no se guarda. */
    synchronized void put(K key, V value) {
        int valueSize = sizeOf.applyAsInt(value);
        V old = map.remove(key);
        if (old != null) {
            size -= sizeOf.applyAsInt(old);
        }
        if (valueSize > maxSize) {
            return;
        }
        map.put(key, value);
        size += valueSize;
        Iterator<Map.Entry<K, V>> eldest = map.entrySet().iterator();
        while (size > maxSize && eldest.hasNext()) {
            size -= sizeOf.applyAsInt(eldest.next().getValue());
            eldest.remove();
        }
    }

    synchronized long size() {
        return size;
    }
}
