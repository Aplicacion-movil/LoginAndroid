package com.example.loginandroid.model.adapters;

import static androidx.core.content.ContextCompat.startActivity;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.EmptyListActivity;
import com.example.loginandroid.R;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.model.Producto;

import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductoViewHolder> {
    public interface OnItemDeletedListener {
        void onItemDeleted();
    }

    private List<Producto> listaProductos;
    private LocalBasketDDBBHandler dbHandler;
    private OnItemDeletedListener listener;

    private boolean isInfoRow;

    public ProductAdapter(Context context, List<Producto> listaProductos, OnItemDeletedListener listener, boolean isInfoRow) {
        this.listaProductos = listaProductos;
        this.dbHandler = new LocalBasketDDBBHandler(context);
        this.listener = listener;
        this.isInfoRow = isInfoRow;
    }

    public ProductAdapter(Context context, List<Producto> listaProductos) {
        this(context, listaProductos, null, false);
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;

        if (!isInfoRow)
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.recyclerview_row, parent, false);
        else
            view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_info_row, parent, false);

        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto producto = listaProductos.get(position);

        double price = producto.getPrice();

        holder.nombre.setText(producto.getName());
        holder.precio.setText(String.format(Locale.getDefault(), "%.2f €", price));
        holder.precioIVA.setText(String.format(Locale.getDefault(), "%.2f €", price * 1.1));
        holder.cantidad.setText(isInfoRow ? "x" + producto.getQuantity() : String.valueOf(producto.getQuantity()));

        if (!isInfoRow) {
            // 1. INCREASE (+) BUTTON CLICK
            holder.btnPlus.setOnClickListener(v -> {
                int currentPos = holder.getAdapterPosition();

                if (currentPos != RecyclerView.NO_POSITION) {
                    int newQty = producto.getQuantity() + 1;

                    // Update SQLite database
                    dbHandler.updateProduct((int)producto.getId(), producto.getName(), (float)producto.getPrice(), newQty, producto.getImage());

                    // Update local list and UI
                    listaProductos.set(currentPos, new Producto(producto.getId(), producto.getProductId(), producto.getName(), producto.getPrice(), newQty, producto.getImage()));
                    notifyItemChanged(currentPos);
                }
            });

            // 2. DECREASE (-) BUTTON CLICK
            holder.btnMinus.setOnClickListener(v -> {
                int currentPos = holder.getAdapterPosition();

                if (currentPos != RecyclerView.NO_POSITION && producto.getQuantity() > 1) {
                    int newQty = producto.getQuantity() - 1;

                    // Update SQLite database
                    dbHandler.updateProduct((int)producto.getId(), producto.getName(), (float)producto.getPrice(), newQty, producto.getImage());

                    // Update local list and UI
                    listaProductos.set(currentPos, new Producto(producto.getId(), producto.getProductId(), producto.getName(), producto.getPrice(), newQty, producto.getImage()));
                    notifyItemChanged(currentPos);
                }
            });

            // 3. DELETE BUTTON CLICK
            holder.btnDelete.setOnClickListener(v -> {
                int currentPos = holder.getAdapterPosition();

                if (currentPos != RecyclerView.NO_POSITION) {
                    // Delete from SQLite database
                    dbHandler.deleteProduct((int)producto.getId());

                    // Remove from local list and update RecyclerView UI
                    listaProductos.remove(currentPos);
                    notifyItemRemoved(currentPos);

                    if (listener != null) {
                        listener.onItemDeleted();
                    }

                    notifyItemRangeChanged(currentPos, listaProductos.size());
                }
            });
        }
        else {
            double ivaPrice = producto.getPrice() * 1.1;
            double totalPrice = ivaPrice * producto.getQuantity();

            if (holder.precioTotal != null) {
                holder.precioTotal.setText(String.format(Locale.getDefault(), "%.2f €", totalPrice));
            }
        }
    }

    @Override
    public int getItemCount() {
        return listaProductos != null ? listaProductos.size() : 0;
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        TextView nombre, precio, cantidad, precioIVA, precioTotal;
        ImageButton btnPlus, btnMinus, btnDelete;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.txtNombre);
            precio = itemView.findViewById(R.id.txtPrecio);
            precioIVA = itemView.findViewById(R.id.txtPrecioIVA);
            cantidad = itemView.findViewById(R.id.txtCantidad);
            precioTotal = itemView.findViewById(R.id.txtPrecioTotal);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}