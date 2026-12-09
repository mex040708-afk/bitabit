package io.github.mex040708afk.bitabit;

import android.os.Bundle;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import io.github.mex040708afk.bitabit.core.BitabitClient;
import io.github.mex040708afk.bitabit.core.Contract;
import java.io.IOException;
import java.util.List;

/** Los álbumes de un artista. */
public final class ArtistFragment extends CatalogListFragment<List<Contract.AlbumSummary>> {

    private static final String ARG_ID = "artistId";
    private static final int COLUMNS = 2;

    static ArtistFragment newInstance(long artistId) {
        ArtistFragment fragment = new ArtistFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, artistId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    List<Contract.AlbumSummary> fetch(BitabitClient client) throws IOException {
        return client.artist(requireArguments().getLong(ARG_ID)).getAlbums();
    }

    @Override
    RecyclerView.LayoutManager newLayoutManager() {
        return new GridLayoutManager(requireContext(), COLUMNS);
    }

    @Override
    RecyclerView.Adapter<?> newAdapter(List<Contract.AlbumSummary> albums) {
        return new AlbumAdapter(albums, BitabitApp.services(requireContext()).covers(),
                album -> catalog().openAlbum(album.getId(), AlbumAdapter.titleOf(requireContext(), album)));
    }

    @Override
    boolean isEmpty(List<Contract.AlbumSummary> albums) {
        return albums.isEmpty();
    }

    @Override
    int emptyMessage() {
        return R.string.albums_empty;
    }
}
