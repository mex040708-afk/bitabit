package io.github.mex040708afk.bitabit;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CoverSizingTest {

    @Test
    public void doesNotShrinkWhatIsAlreadySmall() {
        assertEquals(1, CoverSizing.sampleSize(256, 256, 256, 256));
        assertEquals(1, CoverSizing.sampleSize(300, 300, 256, 256));
    }

    @Test
    public void shrinksByPowersOfTwoKeepingAtLeastTheTarget() {
        assertEquals(2, CoverSizing.sampleSize(512, 512, 256, 256));
        assertEquals(4, CoverSizing.sampleSize(3000, 3000, 600, 600));
    }

    @Test
    public void bothSidesMustStayBigEnough() {
        assertEquals(1, CoverSizing.sampleSize(4000, 500, 400, 400));
    }

    @Test
    public void invalidSizesDoNotShrink() {
        assertEquals(1, CoverSizing.sampleSize(0, 0, 256, 256));
        assertEquals(1, CoverSizing.sampleSize(1000, 1000, 0, 0));
    }
}
