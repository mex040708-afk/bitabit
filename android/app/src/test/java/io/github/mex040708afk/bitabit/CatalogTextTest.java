package io.github.mex040708afk.bitabit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Optional;
import org.junit.Test;

public class CatalogTextTest {

    @Test
    public void emptyBlankAndMissingNamesAreUnnamed() {
        assertTrue(CatalogText.isUnnamed(""));
        assertTrue(CatalogText.isUnnamed("   "));
        assertTrue(CatalogText.isUnnamed(null));
        assertFalse(CatalogText.isUnnamed("Bach"));
    }

    @Test
    public void durationsUnderAnHourAreMinutesAndSeconds() {
        assertEquals("0:00", CatalogText.duration(0));
        assertEquals("0:59", CatalogText.duration(59_999));
        assertEquals("3:05", CatalogText.duration(185_000));
        assertEquals("59:59", CatalogText.duration(3_599_000));
    }

    @Test
    public void durationsFromAnHourShowHours() {
        assertEquals("1:00:00", CatalogText.duration(3_600_000));
        assertEquals("1:20:07", CatalogText.duration(4_807_000));
    }

    @Test
    public void negativeDurationCountsAsZero() {
        assertEquals("0:00", CatalogText.duration(-5));
    }

    @Test
    public void trackNumberFallsBackToPosition() {
        assertEquals(7, CatalogText.trackNumber(Optional.of(7), 0));
        assertEquals(3, CatalogText.trackNumber(Optional.empty(), 2));
        assertEquals(3, CatalogText.trackNumber(Optional.of(0), 2));
    }
}
