package io.github.mex040708afk.bitabit;

import io.github.mex040708afk.bitabit.core.Contract;
import java.util.List;

/** Lo que el catálogo pide a la reproducción; quién la hace de verdad es cosa de otra pieza. */
public interface PlaybackController {

    /** Reproduce {@code tracks} empezando por la de posición {@code startIndex}. */
    void play(List<Contract.Track> tracks, int startIndex);
}
