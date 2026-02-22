package com.example.deberbimestral;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import retrofit2.Response;

// Implementa ambos listeners
public class PedidosListFragment extends Fragment implements PedidoAdapter.OnItemClickListener, PedidoAdapter.OnSyncClickListener {

    private static final String TAG = "PedidosListFragment";

    private RecyclerView recyclerView;
    private PedidoAdapter adapter;
    private AppDatabase db;
    private ApiService apiService;
    private TokenManager tokenManager;

    private List<Pedido> currentPedidos;
    private ActivityResultLauncher<Intent> createFileLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = AppDatabase.getInstance(requireContext());
        tokenManager = new TokenManager(requireContext());
        apiService = RetrofitClient.getApiService();

        registerCreateFileLauncher();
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
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        adapter = new PedidoAdapter();
        recyclerView.setAdapter(adapter);

        loadPedidosFromDb();

        Button btnSincronizarTodo = view.findViewById(R.id.btn_sincronizar_todo);
        Button btnExportarCsv = view.findViewById(R.id.btn_exportar_csv);

        btnSincronizarTodo.setOnClickListener(v -> syncAllPendingOrders());
        btnExportarCsv.setOnClickListener(v -> exportPedidosToCsv());

        // Asegurarse de que ambos listeners están activos
        adapter.setOnItemClickListener(this);
        adapter.setOnSyncClickListener(this);
    }

    // --- Listeners y Lógica de Navegación ---
    @Override
    public void onItemClick(Pedido pedido) {
        if (getActivity() != null) {
            PedidoDetailFragment detailFragment = PedidoDetailFragment.newInstance(pedido);
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, detailFragment)
                    .addToBackStack(null)
                    .commit();
        }
    }

    @Override
    public void onSyncClick(Pedido pedido) {
        Toast.makeText(getContext(), "Sincronizando pedido #" + pedido.id, Toast.LENGTH_SHORT).show();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> doSyncSinglePedido(pedido));
    }

    // --- Carga de Datos ---
    private void loadPedidosFromDb() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            currentPedidos = db.pedidoDao().obtenerTodosLosPedidos();
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> adapter.setPedidos(currentPedidos));
            }
        });
    }

    // --- Lógica de Exportación a CSV ---
    private void registerCreateFileLauncher() {
        createFileLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == android.app.Activity.RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                if (uri != null) {
                    writeCsvToFile(uri);
                }
            }
        });
    }

    private void exportPedidosToCsv() {
        if (currentPedidos == null || currentPedidos.isEmpty()) {
            Toast.makeText(getContext(), "No hay pedidos para exportar.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, "pedidos.csv");

        createFileLauncher.launch(intent);
    }

    private void writeCsvToFile(Uri uri) {
        try (OutputStream outputStream = requireContext().getContentResolver().openOutputStream(uri)) {
            StringBuilder csvContent = new StringBuilder();
            csvContent.append("ID,Cliente,Telefono,Direccion,Detalle,Tipo de Pago,Latitud,Longitud,Fecha Creacion,Estado\n");

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

            for (Pedido pedido : currentPedidos) {
                csvContent.append(String.format(Locale.US,
                        "%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%.5f,%.5f,\"%s\",\"%s\"\n",
                        pedido.id, pedido.nombreCliente, pedido.telefono, pedido.direccion, pedido.detalle,
                        pedido.tipoPago, pedido.latitud, pedido.longitud, sdf.format(new Date(pedido.fechaCreacion)), pedido.estado));
            }

            outputStream.write(csvContent.toString().getBytes(StandardCharsets.UTF_8));
            Toast.makeText(getContext(), "Archivo CSV guardado.", Toast.LENGTH_LONG).show();

        } catch (IOException e) {
            Log.e(TAG, "Error al escribir el archivo CSV", e);
            Toast.makeText(getContext(), "Error al exportar el archivo.", Toast.LENGTH_SHORT).show();
        }
    }

    // --- Lógica de Sincronización ---
    private void syncAllPendingOrders() {
        Toast.makeText(getContext(), "Iniciando sincronización general...", Toast.LENGTH_SHORT).show();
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
                doSyncSinglePedido(pedido);
            }

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> Toast.makeText(getContext(), "Sincronización completada", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void doSyncSinglePedido(Pedido pedido) {
        String token = tokenManager.getToken();
        if (token == null || token.isEmpty()) {
            updatePedidoStatusInDb(pedido.id, "Error", "Token no disponible");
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
    }

    private void updatePedidoStatusInDb(int pedidoId, String status, @Nullable String reason) {
        Log.d(TAG, "Actualizando pedido " + pedidoId + " a estado: " + status + (reason != null ? " Razón: " + reason : ""));
        db.pedidoDao().actualizarEstadoSincronizacion(pedidoId, status);
        loadPedidosFromDb();
    }
}
