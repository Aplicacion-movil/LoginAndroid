package com.example.loginandroid.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.R;
import com.example.loginandroid.databinding.ItemPedidoLineaBinding;
import com.example.loginandroid.network.dto.LineaPedidoDto;
import com.squareup.picasso.Picasso;

import java.util.List;

/** Desglose de productos de un pedido dentro del diálogo. */
public final class PedidoLineasAdapter
        extends RecyclerView.Adapter<PedidoLineasAdapter.LineViewHolder> {
    private final List<LineaPedidoDto> lines;

    public PedidoLineasAdapter(List<LineaPedidoDto> lines) {
        this.lines = lines;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int position) {
        return lines.get(position).getId();
    }

    @NonNull
    @Override
    public LineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new LineViewHolder(ItemPedidoLineaBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        ));
    }

    @Override
    public void onBindViewHolder(@NonNull LineViewHolder holder, int position) {
        holder.bind(lines.get(position));
    }

    @Override
    public int getItemCount() {
        return lines.size();
    }

    static final class LineViewHolder extends RecyclerView.ViewHolder {
        private final ItemPedidoLineaBinding binding;

        LineViewHolder(ItemPedidoLineaBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(LineaPedidoDto line) {
            String unitPrice = PedidoUiFormatter.formatCurrency(line.getPrecioUnitario());
            String subtotal = PedidoUiFormatter.formatCurrency(line.getSubtotal());
            binding.lineProductName.setText(line.getProductoNombre());
            binding.lineQuantityPrice.setText(binding.getRoot().getContext().getString(
                    R.string.order_line_quantity_price,
                    line.getCantidad(),
                    unitPrice
            ));
            binding.lineSubtotal.setText(binding.getRoot().getContext().getString(
                    R.string.order_line_subtotal,
                    subtotal
            ));
            binding.lineProductImage.setContentDescription(binding.getRoot().getContext().getString(
                    R.string.catalog_product_image,
                    line.getProductoNombre()
            ));

            Picasso.get().cancelRequest(binding.lineProductImage);
            if (line.getImagenUrl() == null || line.getImagenUrl().trim().isEmpty()) {
                binding.lineProductImage.setImageResource(R.drawable.ic_product_placeholder);
            } else {
                Picasso.get()
                        .load(line.getImagenUrl())
                        .placeholder(R.drawable.ic_product_placeholder)
                        .error(R.drawable.ic_product_placeholder)
                        .fit()
                        .centerCrop()
                        .into(binding.lineProductImage);
            }
        }
    }
}
