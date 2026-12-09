package io.github.mex040708afk.bitabit;

import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import io.github.mex040708afk.bitabit.core.BitabitClient;
import io.github.mex040708afk.bitabit.core.Contract;
import java.io.IOException;

/** Un álbum: su carátula y datos arriba y la lista de pistas; al pulsar una, empieza a sonar. */
public final class AlbumFragment extends CatalogListFragment<Contract.Album> {

    private static final String ARG_ID = "albumId";

    static AlbumFragment newInstance(long albumId) {
        AlbumFragment fragment = new AlbumFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, albumId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    Contract.Album fetch(BitabitClient client) throws IOException {
        return client.album(requireArguments().getLong(ARG_ID));
    }

    @Override
    RecyclerView.LayoutManager newLayoutManager() {
        return new LinearLayoutManager(requireContext());
    }

    @Override
    RecyclerView.Adapter<?> newAdapter(Contract.Album album) {
        Services services = BitabitApp.services(requireContext());
        return new TrackAdapter(album, services.covers(),
                index -> services.playback().play(album.getTracks(), index));
    }

    @Override
    boolean isEmpty(Contract.Album album) {
        return album.getTracks().isEmpty();
    }

    @Override
    int emptyMessage() {
        return R.string.tracks_empty;
    }
}
