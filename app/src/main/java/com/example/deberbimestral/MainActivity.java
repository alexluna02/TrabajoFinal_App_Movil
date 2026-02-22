package com.example.deberbimestral;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.button.MaterialButtonToggleGroup;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialButtonToggleGroup toggleGroup = findViewById(R.id.action_buttons_container);

        // Cargar el fragmento inicial que corresponde al botón seleccionado por defecto
        if (savedInstanceState == null) {
            openFragment(new PedidosListFragment(), false);
        }

        // Listener para el cambio de selección en el grupo de botones
        toggleGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                Fragment selectedFragment = null;
                if (checkedId == R.id.btn_ver_pedidos) {
                    selectedFragment = new PedidosListFragment();
                } else if (checkedId == R.id.btn_nuevo_pedido) {
                    selectedFragment = new NuevoPedidoFragment();
                }

                if (selectedFragment != null) {
                    openFragment(selectedFragment, false); // No añadimos a la pila de atrás para una navegación tipo "tab"
                }
            }
        });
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
