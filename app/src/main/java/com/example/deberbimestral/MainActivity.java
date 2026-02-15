package com.example.deberbimestral;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnVerPedidos = findViewById(R.id.btn_ver_pedidos);
        Button btnNuevoPedido = findViewById(R.id.btn_nuevo_pedido);

        btnVerPedidos.setOnClickListener(v -> openFragment(new PedidosListFragment(), true));
        btnNuevoPedido.setOnClickListener(v -> openFragment(new NuevoPedidoFragment(), true));

        // Cargar el fragmento de la lista de pedidos por defecto al iniciar
        if (savedInstanceState == null) {
            openFragment(new PedidosListFragment(), false);
        }
    }

    private void openFragment(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }
}
