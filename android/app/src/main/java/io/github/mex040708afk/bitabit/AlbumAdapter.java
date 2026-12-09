package io.github.mex040708afk.bitabit;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import io.github.mex040708afk.bitabit.core.Contract;
import java.util.List;
import java.util.function.Consumer;

/** La rejilla de álbumes: carátula, título y artista. */
final class AlbumAdapter extends RecyclerView.Adapter<AlbumAdapter.Holder> {

    /** Lado al que se reduce la miniatura de la rejilla: es todo lo que da el servidor. */
    private static final int COVER_PX = 256;

    private final List<Contract.AlbumSummary> albums;
    private final CoverLoader covers;
    private final Consumer<Contract.AlbumSummary> onClick;

    AlbumAdapter(List<Contract.AlbumSummary> albums, CoverLoader covers, Consumer<Contract.AlbumSummary> onClick) {
        this.albums = albums;
        this.covers = covers;
        this.onClick = onClick;
    }

    /** El título para la barra superior al abrir el álbum. */
    static String titleOf(Context context, Contract.AlbumSummary album) {
        return CatalogText.isUnnamed(album.getTitle()) ? context.getString(R.string.unnamed) : album.getTitle();
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_album, parent, false));
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        Contract.AlbumSummary album = albums.get(position);
        NameViews.bind(holder.title, album.getTitle(), holder.titleColors);
        NameViews.bind(holder.artist, album.getArtist() == null ? null : album.getArtist().getName(),
                holder.artistColors);
        covers.bind(holder.cover, album.getId(), album.hasCover(), CoverLoader.Kind.THUMBNAIL, COVER_PX);
        holder.itemView.setOnClickListener(v -> onClick.accept(album));
    }

    @Override
    public int getItemCount() {
        return albums.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {

        final ImageView cover;
        final TextView title;
        final TextView artist;
        final ColorStateList titleColors;
        final ColorStateList artistColors;

        Holder(View view) {
            super(view);
            cover = view.findViewById(R.id.cover);
            title = view.findViewById(R.id.title);
            artist = view.findViewById(R.id.artist);
            titleColors = title.getTextColors();
            artistColors = artist.getTextColors();
        }
    }
}
