package io.github.mex040708afk.bitabit;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import java.util.Optional;

/**
 * La pantalla principal: el catálogo. Arriba, el título con «Atrás» y el menú de ajustes;
 * en medio, la pantalla del catálogo que toque (álbumes, artistas, un artista, un álbum), y
 * abajo, las dos pestañas. Los Fragments de dentro se mueven con el FragmentManager hijo.
 */
public final class HomeFragment extends Fragment implements CatalogNavigator {

    private static final String STATE_TAB = "tab";

    private TextView title;
    private View back;
    private View tabAlbums;
    private View tabArtists;
    private boolean artistsTab;
    private FragmentManager.OnBackStackChangedListener backStackListener;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        if (!BitabitApp.services(requireContext()).session().isPresent()) {
            // Se recreó la app después de que el sistema la cerrara: hay que retomar la sesión.
            navigator().start();
            return;
        }
        title = view.findViewById(R.id.title);
        back = view.findViewById(R.id.back);
        tabAlbums = view.findViewById(R.id.tab_albums);
        tabArtists = view.findViewById(R.id.tab_artists);
        artistsTab = savedInstanceState != null && savedInstanceState.getBoolean(STATE_TAB);

        FragmentManager children = getChildFragmentManager();
        OnBackPressedCallback goBack = new OnBackPressedCallback(children.getBackStackEntryCount() > 0) {
            @Override
            public void handleOnBackPressed() {
                children.popBackStack();
            }
        };
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), goBack);
        backStackListener = () -> {
            int depth = children.getBackStackEntryCount();
            goBack.setEnabled(depth > 0);
            back.setVisibility(depth > 0 ? View.VISIBLE : View.GONE);
            title.setText(depth > 0
                    ? children.getBackStackEntryAt(depth - 1).getName()
                    : getString(R.string.app_name));
        };
        children.addOnBackStackChangedListener(backStackListener);

        back.setOnClickListener(v -> children.popBackStack());
        tabAlbums.setOnClickListener(v -> selectTab(true, false));
        tabArtists.setOnClickListener(v -> selectTab(true, true));
        view.findViewById(R.id.more).setOnClickListener(this::showMenu);
        backStackListener.onBackStackChanged();

        tabAlbums.setSelected(!artistsTab);
        tabArtists.setSelected(artistsTab);
        if (children.findFragmentById(R.id.catalog) == null) {
            selectTab(false, artistsTab);
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_TAB, artistsTab);
    }

    @Override
    public void onDestroyView() {
        if (backStackListener != null) {
            getChildFragmentManager().removeOnBackStackChangedListener(backStackListener);
            backStackListener = null;
        }
        super.onDestroyView();
    }

    /** Cambia de pestaña y vacía lo que se hubiera abierto encima de la anterior. */
    private void selectTab(boolean clearStack, boolean artists) {
        FragmentManager children = getChildFragmentManager();
        if (clearStack) {
            if (artists == artistsTab && children.getBackStackEntryCount() == 0) {
                return;
            }
            children.popBackStackImmediate(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
        }
        artistsTab = artists;
        tabAlbums.setSelected(!artists);
        tabArtists.setSelected(artists);
        children.beginTransaction()
                .replace(R.id.catalog, artists ? new ArtistsFragment() : new AlbumsFragment())
                .commit();
    }

    @Override
    public void openArtist(long artistId, String title) {
        push(ArtistFragment.newInstance(artistId), title);
    }

    @Override
    public void openAlbum(long albumId, String title) {
        push(AlbumFragment.newInstance(albumId), title);
    }

    private void push(Fragment screen, String title) {
        // El nombre de la entrada es el título que se enseña arriba mientras esté esa pantalla.
        getChildFragmentManager().beginTransaction()
                .replace(R.id.catalog, screen)
                .addToBackStack(title)
                .commit();
    }

    private void showMenu(View anchor) {
        PopupMenu menu = new PopupMenu(requireContext(), anchor);
        menu.inflate(R.menu.home_menu);
        menu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.menu_diagnostic) {
                navigator().openDiagnostic();
                return true;
            }
            if (item.getItemId() == R.id.menu_logout) {
                BitabitApp.services(requireContext()).session().ifPresent(this::logout);
                return true;
            }
            return false;
        });
        menu.show();
    }

    private void logout(Services.ActiveSession session) {
        Toast.makeText(requireContext(), R.string.logout_running, Toast.LENGTH_SHORT).show();
        Services services = BitabitApp.services(requireContext());
        services.run(getViewLifecycleOwner(),
                () -> {
                    session.client().closeSession(session.sessionId());
                    return Boolean.TRUE;
                },
                closed -> {
                    services.endSession();
                    navigator().showLogin(Optional.of(getString(R.string.logged_out)));
                },
                e -> {
                    // Se olvida igualmente: quedarse sin poder salir sería peor que dejar la
                    // sesión abierta en el servidor, que se puede cerrar desde otro dispositivo.
                    services.endSession();
                    String notice = ErrorMessages.isSessionRejected(e)
                            ? getString(R.string.logged_out)
                            : getString(R.string.logout_offline, ErrorMessages.describe(e).format(getResources()));
                    navigator().showLogin(Optional.of(notice));
                });
    }

    private Navigator navigator() {
        return (Navigator) requireActivity();
    }
}
