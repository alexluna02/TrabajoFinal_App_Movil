package com.example.deberbimestral;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PedidoAdapter extends RecyclerView.Adapter<PedidoAdapter.PedidoViewHolder> {

    private List<Pedido> pedidos = new ArrayList<>();
    private OnSyncClickListener syncListener;
    private OnItemClickListener itemClickListener;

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
        holder.tvClienteNombre.setText(currentPedido.nombreCliente);
        holder.tvEstado.setText(currentPedido.estado);

        switch (currentPedido.estado) {
            case "Sincronizado":
                holder.tvEstado.getBackground().setTint(Color.parseColor("#4CAF50"));
                holder.btnSincronizar.setVisibility(View.GONE);
                break;
            case "Error":
                holder.tvEstado.getBackground().setTint(Color.parseColor("#F44336"));
                holder.btnSincronizar.setVisibility(View.VISIBLE);
                break;
            default:
                holder.tvEstado.getBackground().setTint(Color.parseColor("#FFC107"));
                holder.btnSincronizar.setVisibility(View.VISIBLE);
                break;
        }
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
        private final TextView tvClienteNombre;
        private final TextView tvEstado;
        private final Button btnSincronizar;

        public PedidoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClienteNombre = itemView.findViewById(R.id.tv_cliente_nombre);
            tvEstado = itemView.findViewById(R.id.tv_estado);
            btnSincronizar = itemView.findViewById(R.id.btn_sincronizar_item);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (itemClickListener != null && position != RecyclerView.NO_POSITION) {
                    itemClickListener.onItemClick(pedidos.get(position));
                }
            });

            btnSincronizar.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (syncListener != null && position != RecyclerView.NO_POSITION) {
                    syncListener.onSyncClick(pedidos.get(position));
                }
            });
        }
    }

    // --- Listeners ---
    public interface OnSyncClickListener {
        void onSyncClick(Pedido pedido);
    }

    public void setOnSyncClickListener(OnSyncClickListener listener) {
        this.syncListener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(Pedido pedido);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }
}
