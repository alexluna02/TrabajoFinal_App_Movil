package com.example.deberbimestral;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.android.gms.maps.model.LatLng;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PedidoDetailFragment extends Fragment {

    private static final String ARG_PEDIDO = "pedido_seleccionado";

    private Pedido pedido;

    public static PedidoDetailFragment newInstance(Pedido pedido) {
        PedidoDetailFragment fragment = new PedidoDetailFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_PEDIDO, pedido);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            pedido = getArguments().getParcelable(ARG_PEDIDO);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pedido_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (pedido == null) return;

        // Encontrar todas las vistas
        ImageView ivDetailPhoto = view.findViewById(R.id.iv_detail_photo);
        TextView tvDetailCliente = view.findViewById(R.id.tv_detail_cliente);
        TextView tvDetailTelefono = view.findViewById(R.id.tv_detail_telefono);
        TextView tvDetailDireccion = view.findViewById(R.id.tv_detail_direccion);
        TextView tvDetailDetalle = view.findViewById(R.id.tv_detail_detalle);
        TextView tvDetailPago = view.findViewById(R.id.tv_detail_pago);
        TextView tvDetailFecha = view.findViewById(R.id.tv_detail_fecha);
        TextView tvDetailCoordenadas = view.findViewById(R.id.tv_detail_coordenadas);
        TextView tvDetailEstado = view.findViewById(R.id.tv_detail_estado);
        Button btnIniciarRuta = view.findViewById(R.id.btn_iniciar_ruta);

        // Poblar los datos
        tvDetailCliente.setText(pedido.nombreCliente);
        tvDetailTelefono.setText(pedido.telefono);
        tvDetailDireccion.setText(pedido.direccion);
        tvDetailDetalle.setText(pedido.detalle != null && !pedido.detalle.isEmpty() ? pedido.detalle : "Sin detalles");
        tvDetailPago.setText(pedido.tipoPago);
        tvDetailEstado.setText(pedido.estado);

        // Formatear datos
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        tvDetailFecha.setText(sdf.format(new Date(pedido.fechaCreacion)));
        String coordenadas = String.format(Locale.getDefault(), "%.5f, %.5f", pedido.latitud, pedido.longitud);
        tvDetailCoordenadas.setText(coordenadas);

        // Configurar el color del estado
        int statusColor;
        switch (pedido.estado) {
            case "Sincronizado":
                statusColor = Color.parseColor("#4CAF50");
                break;
            case "Error":
                statusColor = Color.parseColor("#F44336");
                break;
            default:
                statusColor = Color.parseColor("#FFC107");
                break;
        }
        GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setShape(GradientDrawable.RECTANGLE);
        statusBackground.setColor(statusColor);
        statusBackground.setCornerRadius(16f);
        tvDetailEstado.setBackground(statusBackground);

        // Cargar la imagen con Glide
        if (pedido.fotoPath != null && !pedido.fotoPath.isEmpty()) {
            Glide.with(this).load(new File(pedido.fotoPath)).placeholder(android.R.drawable.ic_menu_gallery).error(android.R.drawable.ic_menu_report_image).into(ivDetailPhoto);
        } else {
            ivDetailPhoto.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Configurar el listener del botón del mapa
        btnIniciarRuta.setOnClickListener(v -> {
            LatLng destino = new LatLng(pedido.latitud, pedido.longitud);
            MapRouteFragment mapFragment = MapRouteFragment.newInstance(destino);

            if (getActivity() != null) {
                getActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, mapFragment)
                        .addToBackStack(null) // Permite volver atrás
                        .commit();
            }
        });
    }
}
