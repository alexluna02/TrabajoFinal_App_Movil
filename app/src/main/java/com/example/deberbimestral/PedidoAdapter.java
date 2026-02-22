package com.example.deberbimestral;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    private List<Pedido> pedidos = new ArrayList<>();
    private OnItemClickListener itemClickListener;
    private OnSyncClickListener syncClickListener;

    @NonNull
    @Override
    public PedidoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item_pedido, parent, false);
        return new PedidoViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull PedidoViewHolder holder, int position) {
        Pedido currentPedido = pedidos.get(position);

        holder.tvPedidoTitle.setText(String.format("Pedido #%d", currentPedido.id));
        holder.tvClienteNombre.setText(currentPedido.nombreCliente);
        holder.tvPedidoTelefono.setText(currentPedido.telefono);
        holder.tvEstado.setText(currentPedido.estado);

        int statusColor;
        switch (currentPedido.estado) {
            case "Sincronizado":
                statusColor = Color.parseColor("#4CAF50"); // Verde
                holder.btnSincronizar.setVisibility(View.GONE);
                break;
            case "Error":
                statusColor = Color.parseColor("#F44336"); // Rojo
                holder.btnSincronizar.setVisibility(View.VISIBLE);
                break;
            default: // Pendiente
                statusColor = Color.parseColor("#FFC107"); // Amarillo
                holder.btnSincronizar.setVisibility(View.VISIBLE);
                break;
        }
        GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setShape(GradientDrawable.RECTANGLE);
        statusBackground.setColor(statusColor);
        statusBackground.setCornerRadius(16f);
        holder.tvEstado.setBackground(statusBackground);
    }

    @Override
    public int getItemCount() {
        return pedidos.size();
    }

    public void setPedidos(List<Pedido> pedidos) {
        this.pedidos = pedidos;
        notifyDataSetChanged();
    }

    class PedidoViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvPedidoTitle;
        private final TextView tvEstado;
        private final TextView tvClienteNombre;
        private final TextView tvPedidoTelefono;
        private final MaterialButton btnSincronizar;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPedidoTitle = itemView.findViewById(R.id.tv_pedido_title);
            tvEstado = itemView.findViewById(R.id.tv_estado);
            tvClienteNombre = itemView.findViewById(R.id.tv_cliente_nombre);
            tvPedidoTelefono = itemView.findViewById(R.id.tv_pedido_telefono);
            btnSincronizar = itemView.findViewById(R.id.btn_sincronizar_item);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (itemClickListener != null && position != RecyclerView.NO_POSITION) {
                    itemClickListener.onItemClick(pedidos.get(position));
                }
            });

            btnSincronizar.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (syncClickListener != null && position != RecyclerView.NO_POSITION) {
                    syncClickListener.onSyncClick(pedidos.get(position));
                }
            });
        }
    }

    // Listeners
    public interface OnItemClickListener {
        void onItemClick(Pedido pedido);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public interface OnSyncClickListener {
        void onSyncClick(Pedido pedido);
    }

    public void setOnSyncClickListener(OnSyncClickListener listener) {
        this.syncClickListener = listener;
    }
}
