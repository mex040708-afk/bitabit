package io.github.mex040708afk.bitabit;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import io.github.mex040708afk.bitabit.core.Contract;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Cabecera del álbum (carátula grande y datos) seguida de sus pistas numeradas. */
final class TrackAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_TRACK = 1;
    /** Lado al que se reduce el original de la cabecera: sobra para una carátula de 240 dp. */
    private static final int HEADER_COVER_PX = 720;

    private final Contract.Album album;
    private final CoverLoader covers;
    private final IntConsumer onTrack;

    /** @param onTrack recibe la posición de la pista pulsada dentro de las pistas del álbum */
    TrackAdapter(Contract.Album album, CoverLoader covers, IntConsumer onTrack) {
        this.album = album;
        this.covers = covers;
        this.onTrack = onTrack;
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? TYPE_HEADER : TYPE_TRACK;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(inflater.inflate(R.layout.item_album_header, parent, false));
        }
        return new TrackHolder(inflater.inflate(R.layout.item_track, parent, false));
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderHolder) {
            bindHeader((HeaderHolder) holder);
        } else {
            bindTrack((TrackHolder) holder, position - 1);
        }
    }

    private void bindHeader(HeaderHolder h) {
        NameViews.bind(h.title, album.getTitle(), h.titleColors);
        NameViews.bind(h.artist, album.getArtist() == null ? null : album.getArtist().getName(), h.artistColors);
        h.details.setText(details(h.itemView.getResources()));
        covers.bind(h.cover, album.getId(), album.hasCover(), CoverLoader.Kind.ORIGINAL, HEADER_COVER_PX);
    }

    /** Año, número de pistas y duración total, sin enseñar el formato técnico. */
    private String details(Resources resources) {
        List<String> parts = new ArrayList<>();
        album.getYear().ifPresent(year -> parts.add(String.valueOf(year)));
        int count = album.getTracks().size();
        parts.add(resources.getQuantityString(R.plurals.track_count, count, count));
        parts.add(CatalogText.duration(album.getDurationMs()));
        return String.join(resources.getString(R.string.separator), parts);
    }

    private void bindTrack(TrackHolder h, int index) {
        Contract.Track track = album.getTracks().get(index);
        h.number.setText(String.valueOf(CatalogText.trackNumber(track.getTrackNumber(), index)));
        NameViews.bind(h.title, track.getTitle(), h.titleColors);
        h.duration.setText(CatalogText.duration(track.getDurationMs()));
        h.itemView.setOnClickListener(v -> onTrack.accept(index));
    }

    @Override
    public int getItemCount() {
        return album.getTracks().size() + 1;
    }

    static final class HeaderHolder extends RecyclerView.ViewHolder {

        final ImageView cover;
        final TextView title;
        final TextView artist;
        final TextView details;
        final ColorStateList titleColors;
        final ColorStateList artistColors;

        HeaderHolder(View view) {
            super(view);
            cover = view.findViewById(R.id.cover);
            title = view.findViewById(R.id.title);
            artist = view.findViewById(R.id.artist);
            details = view.findViewById(R.id.details);
            titleColors = title.getTextColors();
            artistColors = artist.getTextColors();
        }
    }

    static final class TrackHolder extends RecyclerView.ViewHolder {

        final TextView number;
        final TextView title;
        final TextView duration;
        final ColorStateList titleColors;

        TrackHolder(View view) {
            super(view);
            number = view.findViewById(R.id.number);
            title = view.findViewById(R.id.title);
            duration = view.findViewById(R.id.duration);
            titleColors = title.getTextColors();
        }
    }
}
