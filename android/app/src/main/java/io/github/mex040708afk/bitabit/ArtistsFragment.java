package io.github.mex040708afk.bitabit;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import io.github.mex040708afk.bitabit.core.BitabitClient;
import io.github.mex040708afk.bitabit.core.Contract;
import java.io.IOException;
import java.util.List;

/** Los artistas de álbum de la biblioteca; al pulsar uno se abren sus álbumes. */
public final class ArtistsFragment extends CatalogListFragment<List<Contract.ArtistSummary>> {

    @Override
    List<Contract.ArtistSummary> fetch(BitabitClient client) throws IOException {
        return client.artists();
    }

    @Override
    RecyclerView.LayoutManager newLayoutManager() {
        return new LinearLayoutManager(requireContext());
    }

    @Override
    RecyclerView.Adapter<?> newAdapter(List<Contract.ArtistSummary> artists) {
        return new ArtistAdapter(artists, artist -> {
            String title = CatalogText.isUnnamed(artist.getName())
                    ? getString(R.string.unnamed) : artist.getName();
            catalog().openArtist(artist.getId(), title);
        });
    }

    @Override
    boolean isEmpty(List<Contract.ArtistSummary> artists) {
        return artists.isEmpty();
    }

    @Override
    int emptyMessage() {
        return R.string.artists_empty;
    }
}
