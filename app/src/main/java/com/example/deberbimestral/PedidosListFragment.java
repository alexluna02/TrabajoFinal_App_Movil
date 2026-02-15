package com.example.deberbimestral;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import retrofit2.Response;

public class PedidosListFragment extends Fragment implements PedidoAdapter.OnItemClickListener {

    private static final String TAG = "PedidosListFragment";

    private RecyclerView recyclerView;
    private PedidoAdapter adapter;
    private AppDatabase db;
    private ApiService apiService;
    private TokenManager tokenManager;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = AppDatabase.getInstance(requireContext());
        tokenManager = new TokenManager(requireContext());
        apiService = RetrofitClient.getApiService();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedidos_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.rv_pedidos);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PedidoAdapter();
        recyclerView.setAdapter(adapter);

        loadPedidosFromDb();

        Button btnSincronizarTodo = view.findViewById(R.id.btn_sincronizar_todo);
        btnSincronizarTodo.setOnClickListener(v -> syncAllPendingOrders());

        // Asignamos los listeners
        adapter.setOnSyncClickListener(this::syncSinglePedido);
        adapter.setOnItemClickListener(this);
    }

    @Override
    public void onItemClick(Pedido pedido) {
        if (getActivity() != null) {
            PedidoDetailFragment detailFragment = PedidoDetailFragment.newInstance(pedido);

            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, detailFragment)
                    .addToBackStack(null) // Permite al usuario volver a la lista con el botón de retroceso
                    .commit();
        }
    }

    private void loadPedidosFromDb() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            List<Pedido> pedidos = db.pedidoDao().obtenerTodosLosPedidos();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> adapter.setPedidos(pedidos));
            }
        });
    }

    private void syncAllPendingOrders() {
        Toast.makeText(getContext(), "Iniciando sincronización...", Toast.LENGTH_SHORT).show();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            List<Pedido> pendingPedidos = db.pedidoDao().obtenerTodosLosPedidos().stream()
                    .filter(p -> "Pendiente".equals(p.estado) || "Error".equals(p.estado))
                    .collect(Collectors.toList());

            if (pendingPedidos.isEmpty()) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "No hay pedidos pendientes para sincronizar", Toast.LENGTH_SHORT).show());
                }
                return;
            }

            for (Pedido pedido : pendingPedidos) {
                syncSinglePedido(pedido);
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Sincronización completada", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void syncSinglePedido(Pedido pedido) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            String token = tokenManager.getToken();
            if (token == null || token.isEmpty()) {
                updatePedidoStatusInDb(pedido.id, "Error", "Token no disponible. Inicia sesión de nuevo.");
                return;
            }

            try {
                Response<Void> response = apiService.sincronizarPedido("Bearer " + token, pedido).execute();
                if (response.isSuccessful()) {
                    updatePedidoStatusInDb(pedido.id, "Sincronizado", null);
                } else {
                    String errorBody = response.errorBody() != null ? response.errorBody().string() : "Respuesta no exitosa.";
                    updatePedidoStatusInDb(pedido.id, "Error", "API Error " + response.code() + ": " + errorBody);
                }
            } catch (IOException e) {
                Log.e(TAG, "Error de red al sincronizar", e);
                updatePedidoStatusInDb(pedido.id, "Error", "Error de red: " + e.getMessage());
            }
        });
    }

    private void updatePedidoStatusInDb(int pedidoId, String status, @Nullable String reason) {
        Log.d(TAG, "Actualizando pedido " + pedidoId + " a estado: " + status + (reason != null ? " Razón: " + reason : ""));
        db.pedidoDao().actualizarEstadoSincronizacion(pedidoId, status);
        loadPedidosFromDb();
    }
}
