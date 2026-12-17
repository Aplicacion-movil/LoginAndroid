package com.example.loginandroid.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.R;
import com.example.loginandroid.databinding.RecyclerviewRowBinding;
import com.example.loginandroid.model.BasketTotals;
import com.example.loginandroid.model.ItemCarrito;

import java.util.Collections;
import java.util.List;

import static com.example.loginandroid.ui.adapters.PedidoUiFormatter.formatCurrency;

public final class BasketAdapter extends RecyclerView.Adapter<BasketAdapter.Row> {
    public interface QuantityListener {
        void onQuantityChanged(ItemCarrito product, int quantity);
    }

    private final QuantityListener listener;
    private List<ItemCarrito> products = Collections.emptyList();

    public BasketAdapter(QuantityListener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    public void setProducts(List<ItemCarrito> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @Override
    public long getItemId(int position) {
        return products.get(position).getId();
    }

    @NonNull
    @Override
    public Row onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new Row(RecyclerviewRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Row holder, int position) {
        ItemCarrito product = products.get(position);
        RecyclerviewRowBinding row = holder.binding;
        row.productName.setText(product.getName());
        row.productImage.setContentDescription(row.getRoot().getContext()
                .getString(R.string.basket_product_image, product.getName()));
        ProductImages.load(row.productImage, product.getImage());
        row.unitPrice.setText(row.getRoot().getContext().getString(R.string.basket_unit_price,
                formatCurrency(BasketTotals.unitPrice(product).doubleValue())));
        row.lineTotal.setText(formatCurrency(BasketTotals.lineSubtotal(product).doubleValue()));
        row.quantity.setText(String.valueOf(product.getQuantity()));
        row.decrease.setEnabled(product.getQuantity() > 1);
        row.increase.setEnabled(product.getQuantity() < Integer.MAX_VALUE);
        row.decrease.setOnClickListener(view -> changeQuantity(holder, -1));
        row.increase.setOnClickListener(view -> changeQuantity(holder, 1));
        row.remove.setOnClickListener(view -> {
            int index = holder.getBindingAdapterPosition();
            if (index != RecyclerView.NO_POSITION) {
                listener.onQuantityChanged(products.get(index), 0);
            }
        });
    }

    private void changeQuantity(Row holder, int change) {
        int position = holder.getBindingAdapterPosition();
        if (position != RecyclerView.NO_POSITION) {
            ItemCarrito product = products.get(position);
            listener.onQuantityChanged(product, product.getQuantity() + change);
        }
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static final class Row extends RecyclerView.ViewHolder {
        final RecyclerviewRowBinding binding;

        Row(RecyclerviewRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
