package io.github.mex040708afk.bitabit;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import io.github.mex040708afk.bitabit.core.BitabitClient;
import java.io.IOException;
import java.util.Optional;

/**
 * Lo común de las pantallas del catálogo: una lista que se pide a la API, con aviso de carga,
 * de error con «Reintentar» y de lista vacía. Lo pedido se guarda en el Fragment, así que al
 * volver atrás (la vista se recrea, el Fragment no) no hay que pedirlo otra vez.
 */
abstract class CatalogListFragment<T> extends Fragment {

    private T data;
    private RecyclerView list;
    private TextView status;
    private Button retry;

    CatalogListFragment() {
        super(R.layout.fragment_catalog_list);
    }

    /** La llamada a la API. Corre en el ejecutor, no en el hilo principal. */
    abstract T fetch(BitabitClient client) throws IOException;

    abstract RecyclerView.LayoutManager newLayoutManager();

    abstract RecyclerView.Adapter<?> newAdapter(T data);

    abstract boolean isEmpty(T data);

    /** El texto que se enseña si la lista llega vacía. */
    abstract int emptyMessage();

    final CatalogNavigator catalog() {
        return (CatalogNavigator) requireParentFragment();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        list = view.findViewById(R.id.list);
        status = view.findViewById(R.id.status);
        retry = view.findViewById(R.id.retry);
        list.setLayoutManager(newLayoutManager());
        retry.setOnClickListener(v -> request());
        if (data != null) {
            show(data);
        } else {
            request();
        }
    }

    @Override
    public void onDestroyView() {
        list.setAdapter(null);
        super.onDestroyView();
    }

    private void request() {
        Services services = BitabitApp.services(requireContext());
        Optional<Services.ActiveSession> session = services.session();
        if (!session.isPresent()) {
            // Se recreó la app después de que el sistema la cerrara: hay que retomar la sesión.
            ((Navigator) requireActivity()).start();
            return;
        }
        retry.setVisibility(View.GONE);
        list.setVisibility(View.GONE);
        status.setVisibility(View.VISIBLE);
        status.setTextAppearance(R.style.Bb_Text_Secondary);
        status.setText(R.string.loading);
        BitabitClient client = session.get().client();
        services.run(getViewLifecycleOwner(), () -> fetch(client),
                result -> {
                    data = result;
                    show(result);
                },
                e -> {
                    if (ErrorMessages.isSessionRejected(e)) {
                        services.endSession();
                        ((Navigator) requireActivity())
                                .showLogin(Optional.of(getString(R.string.session_expired)));
                        return;
                    }
                    status.setTextAppearance(R.style.Bb_Text_Error);
                    status.setText(ErrorMessages.describe(e).format(getResources()));
                    retry.setVisibility(View.VISIBLE);
                });
    }

    private void show(T result) {
        if (isEmpty(result)) {
            list.setVisibility(View.GONE);
            status.setTextAppearance(R.style.Bb_Text_Secondary);
            status.setText(emptyMessage());
            status.setVisibility(View.VISIBLE);
            return;
        }
        status.setVisibility(View.GONE);
        list.setAdapter(newAdapter(result));
        list.setVisibility(View.VISIBLE);
    }
}
