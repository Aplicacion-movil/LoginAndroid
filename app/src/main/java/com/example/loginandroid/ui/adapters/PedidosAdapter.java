package com.example.loginandroid.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.R;
import com.example.loginandroid.databinding.ItemPedidoBinding;
import com.example.loginandroid.network.dto.PedidoDto;

import java.util.ArrayList;
import java.util.List;

/** Adaptador del historial, conservando el orden recibido desde la API. */
public final class PedidosAdapter extends RecyclerView.Adapter<PedidosAdapter.OrderViewHolder> {
    public interface OnOrderClickListener {
        void onOrderClick(PedidoDto order);
    }

    private final List<PedidoDto> orders = new ArrayList<>();
    private final OnOrderClickListener listener;

    public PedidosAdapter(OnOrderClickListener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    public void submitOrders(List<PedidoDto> newOrders) {
        int previousSize = orders.size();
        orders.clear();
        if (previousSize > 0) {
            notifyItemRangeRemoved(0, previousSize);
        }
        orders.addAll(newOrders);
        if (!newOrders.isEmpty()) {
            notifyItemRangeInserted(0, newOrders.size());
        }
    }

    @Override
    public long getItemId(int position) {
        return orders.get(position).getId();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new OrderViewHolder(ItemPedidoBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        ));
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        holder.bind(orders.get(position));
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    final class OrderViewHolder extends RecyclerView.ViewHolder {
        private final ItemPedidoBinding binding;

        OrderViewHolder(ItemPedidoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.getRoot().setOnClickListener(ignored -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    listener.onOrderClick(orders.get(position));
                }
            });
        }

        void bind(PedidoDto order) {
            String formattedDate = PedidoUiFormatter.formatDate(order.getFechaPedido());
            String formattedTotal = PedidoUiFormatter.formatCurrency(order.getTotal());
            binding.orderId.setText(binding.getRoot().getContext().getString(
                    R.string.order_id,
                    order.getId()
            ));
            binding.orderDate.setText(formattedDate);
            binding.orderCustomer.setText(binding.getRoot().getContext().getString(
                    R.string.order_customer,
                    order.getClienteNombre()
            ));
            binding.orderItems.setText(binding.getRoot().getResources().getQuantityString(
                    R.plurals.order_item_count,
                    order.getNumeroArticulos(),
                    order.getNumeroArticulos()
            ));
            binding.orderTotal.setText(formattedTotal);
            binding.getRoot().setContentDescription(binding.getRoot().getContext().getString(
                    R.string.order_open_details,
                    order.getId(),
                    formattedDate,
                    formattedTotal
            ));
        }
    }
}
