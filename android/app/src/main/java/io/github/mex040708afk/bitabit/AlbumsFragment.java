package io.github.mex040708afk.bitabit;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import io.github.mex040708afk.bitabit.core.BitabitClient;
import io.github.mex040708afk.bitabit.core.Contract;
import java.io.IOException;
import java.util.List;

/** Todos los álbumes, en rejilla de dos columnas y por orden alfabético. */
public final class AlbumsFragment extends CatalogListFragment<List<Contract.AlbumSummary>> {

    private static final int COLUMNS = 2;

    @Override
    List<Contract.AlbumSummary> fetch(BitabitClient client) throws IOException {
        return client.albums(BitabitClient.AlbumSort.NAME);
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
