package io.github.mex040708afk.bitabit;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import io.github.mex040708afk.bitabit.core.Contract;
import java.util.List;
import java.util.function.Consumer;

/** La lista de artistas, con cuántos álbumes tiene cada uno. */
final class ArtistAdapter extends RecyclerView.Adapter<ArtistAdapter.Holder> {

    private final List<Contract.ArtistSummary> artists;
    private final Consumer<Contract.ArtistSummary> onClick;

    ArtistAdapter(List<Contract.ArtistSummary> artists, Consumer<Contract.ArtistSummary> onClick) {
        this.artists = artists;
        this.onClick = onClick;
    }

    @Override
    public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_artist, parent, false));
    }

    @Override
    public void onBindViewHolder(Holder holder, int position) {
        Contract.ArtistSummary artist = artists.get(position);
        NameViews.bind(holder.name, artist.getName(), holder.nameColors);
        holder.albums.setText(holder.itemView.getResources().getQuantityString(
                R.plurals.album_count, artist.getAlbumCount(), artist.getAlbumCount()));
        holder.itemView.setOnClickListener(v -> onClick.accept(artist));
    }

    @Override
    public int getItemCount() {
        return artists.size();
    }

    static final class Holder extends RecyclerView.ViewHolder {

        final TextView name;
        final TextView albums;
        final ColorStateList nameColors;

        Holder(View view) {
            super(view);
            name = view.findViewById(R.id.name);
            albums = view.findViewById(R.id.albums);
            nameColors = name.getTextColors();
        }
    }
}
