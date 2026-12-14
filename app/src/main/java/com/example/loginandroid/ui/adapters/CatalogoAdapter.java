package com.example.loginandroid.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.R;
import com.example.loginandroid.databinding.ItemCatalogoBinding;
import com.example.loginandroid.network.dto.ProductoDto;
import com.squareup.picasso.Picasso;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Adaptador del catálogo remoto con cantidades estables por ID de producto. */
public final class CatalogoAdapter extends RecyclerView.Adapter<CatalogoAdapter.ProductViewHolder> {
    public interface OnAddToBasketListener {
        boolean onAddToBasket(ProductoDto product, int quantity);
    }

    private final List<ProductoDto> products = new ArrayList<>();
    private final CatalogSelectionState selectionState = new CatalogSelectionState();
    private final OnAddToBasketListener listener;
    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));

    public CatalogoAdapter(OnAddToBasketListener listener) {
        this.listener = listener;
        setHasStableIds(true);
    }

    public void submitProducts(List<ProductoDto> newProducts) {
        int previousSize = products.size();
        products.clear();
        if (previousSize > 0) {
            notifyItemRangeRemoved(0, previousSize);
        }
        products.addAll(newProducts);
        if (!newProducts.isEmpty()) {
            notifyItemRangeInserted(0, newProducts.size());
        }

        Set<Long> activeIds = new HashSet<>();
        for (ProductoDto product : products) {
            activeIds.add(product.getId());
        }
        selectionState.retainProducts(activeIds);
    }

    @Override
    public long getItemId(int position) {
        return products.get(position).getId();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCatalogoBinding binding = ItemCatalogoBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ProductViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        ProductoDto product = products.get(position);
        int quantity = selectionState.getQuantity(product.getId());
        boolean favorite = selectionState.isFavorite(product.getId());
        holder.bind(product, quantity, favorite);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    final class ProductViewHolder extends RecyclerView.ViewHolder {
        private final ItemCatalogoBinding binding;

        ProductViewHolder(ItemCatalogoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.decreaseButton.setOnClickListener(view -> updateQuantity(false));
            binding.increaseButton.setOnClickListener(view -> updateQuantity(true));
            binding.favoriteButton.setOnClickListener(view -> toggleFavorite());
            binding.addToBasketButton.setOnClickListener(view -> addToBasket());
        }

        void bind(ProductoDto product, int quantity, boolean favorite) {
            binding.productName.setText(product.getNombre());
            binding.productCategory.setText(product.getCategoria());
            binding.productPrice.setText(currencyFormat.format(product.getPrecio()));
            binding.productStock.setText(binding.getRoot().getResources().getQuantityString(
                    R.plurals.catalog_stock_available,
                    product.getStock(),
                    product.getStock()
            ));
            binding.productQuantity.setText(String.valueOf(quantity));
            binding.decreaseButton.setEnabled(quantity > 1);
            binding.increaseButton.setEnabled(quantity < product.getStock());
            binding.addToBasketButton.setEnabled(product.getStock() > 0);

            binding.favoriteButton.setImageResource(
                    favorite ? R.drawable.ic_favorite_24 : R.drawable.ic_favorite_border_24
            );
            binding.favoriteButton.setContentDescription(binding.getRoot().getContext().getString(
                    favorite ? R.string.catalog_unmark_favorite : R.string.catalog_mark_favorite
            ));

            binding.productImage.setContentDescription(binding.getRoot().getContext().getString(
                    R.string.catalog_product_image,
                    product.getNombre()
            ));
            loadImage(product.getImagenUrl());
        }

        private void loadImage(String imageUrl) {
            Picasso.get().cancelRequest(binding.productImage);
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                binding.productImage.setImageResource(R.drawable.ic_product_placeholder);
                return;
            }
            Picasso.get()
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_product_placeholder)
                    .error(R.drawable.ic_product_placeholder)
                    .fit()
                    .centerCrop()
                    .into(binding.productImage);
        }

        private void updateQuantity(boolean increment) {
            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION) {
                return;
            }

            ProductoDto product = products.get(position);
            if (increment) {
                selectionState.increment(product.getId(), product.getStock());
            } else {
                selectionState.decrement(product.getId());
            }
            notifyItemChanged(position);
        }

        private void toggleFavorite() {
            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION) {
                return;
            }
            selectionState.toggleFavorite(products.get(position).getId());
            notifyItemChanged(position);
        }

        private void addToBasket() {
            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION) {
                return;
            }

            ProductoDto product = products.get(position);
            int quantity = selectionState.getQuantity(product.getId());
            if (listener.onAddToBasket(product, quantity)) {
                selectionState.resetQuantity(product.getId());
                notifyItemChanged(position);
            }
        }
    }
}
