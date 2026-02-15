package com.example.deberbimestral;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;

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

        ImageView ivDetailPhoto = view.findViewById(R.id.iv_detail_photo);
        TextView tvDetailCliente = view.findViewById(R.id.tv_detail_cliente);
        TextView tvDetailTelefono = view.findViewById(R.id.tv_detail_telefono);
        TextView tvDetailDireccion = view.findViewById(R.id.tv_detail_direccion);
        TextView tvDetailFecha = view.findViewById(R.id.tv_detail_fecha);
        TextView tvDetailCoordenadas = view.findViewById(R.id.tv_detail_coordenadas);

        tvDetailCliente.setText(pedido.nombreCliente);
        tvDetailTelefono.setText(pedido.telefono);
        tvDetailDireccion.setText(pedido.direccion);

        // Formatear la fecha
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        tvDetailFecha.setText(sdf.format(new Date(pedido.fechaCreacion)));

        // Formatear las coordenadas
        String coordenadas = String.format(Locale.getDefault(), "%.5f, %.5f", pedido.latitud, pedido.longitud);
        tvDetailCoordenadas.setText(coordenadas);

        // Cargar la imagen con Glide
        if (pedido.fotoPath != null && !pedido.fotoPath.isEmpty()) {
            Glide.with(this)
                 .load(new File(pedido.fotoPath))
                 .placeholder(R.drawable.status_background) // Una imagen de carga mientras se obtiene la real
                 .error(R.drawable.ic_launcher_background) // Una imagen en caso de error
                 .into(ivDetailPhoto);
        } else {
             ivDetailPhoto.setImageResource(R.drawable.ic_launcher_background); // Imagen por defecto
        }
    }
}
