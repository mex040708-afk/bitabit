package io.github.mex040708afk.bitabit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class BoundedCacheTest {

    /** Un valor falso que pesa lo que dice su texto, como un Bitmap pesa sus bytes. */
    private static BoundedCache<Long, String> cache(long max) {
        return new BoundedCache<>(max, String::length);
    }

    @Test
    public void evictsTheLeastRecentlyUsedWhenFull() {
        BoundedCache<Long, String> cache = cache(10);
        cache.put(1L, "aaaa");
        cache.put(2L, "bbbb");
        cache.get(1L);
        cache.put(3L, "cccc");

        assertTrue(cache.get(1L).isPresent());
        assertFalse(cache.get(2L).isPresent());
        assertTrue(cache.get(3L).isPresent());
        assertEquals(8, cache.size());
    }

    @Test
    public void replacingAKeyAdjustsTheSize() {
        BoundedCache<Long, String> cache = cache(10);
        cache.put(1L, "aaaa");
        cache.put(1L, "bb");

        assertEquals(2, cache.size());
        assertEquals("bb", cache.get(1L).orElseThrow());
    }

    @Test
    public void aValueBiggerThanTheCacheIsNotKept() {
        BoundedCache<Long, String> cache = cache(3);
        cache.put(1L, "aa");
        cache.put(2L, "bbbb");

        assertFalse(cache.get(2L).isPresent());
        assertTrue(cache.get(1L).isPresent());
        assertEquals(2, cache.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsANonPositiveLimit() {
        cache(0);
    }
}
