package com.example.loginandroid.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.R;
import com.example.loginandroid.databinding.ItemCatalogoBinding;
import com.example.loginandroid.network.dto.ProductoDto;

import java.text.NumberFormat;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Adaptador del catálogo remoto con cantidades estables por ID de producto. */
public final class CatalogoAdapter extends RecyclerView.Adapter<CatalogoAdapter.ProductViewHolder> {
    public interface OnAddToBasketListener {
        boolean onAddToBasket(ProductoDto product, int quantity);
    }

    public interface OnFavoriteChangeListener {
        boolean onFavoriteChange(ProductoDto product, boolean favorite);
    }

    private List<ProductoDto> catalogProducts = Collections.emptyList();
    private List<ProductoDto> products = Collections.emptyList();
    private final CatalogSelectionState selectionState = new CatalogSelectionState();
    private final Set<Long> favoriteIds = new HashSet<>();
    private final OnAddToBasketListener basketListener;
    private final OnFavoriteChangeListener favoriteListener;
    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));

    public CatalogoAdapter(OnAddToBasketListener basketListener, OnFavoriteChangeListener favoriteListener) {
        this.basketListener = basketListener;
        this.favoriteListener = favoriteListener;
        setHasStableIds(true);
    }

    public void setFavoriteIds(Set<Long> ids) {
        if (!favoriteIds.equals(ids)) {
            favoriteIds.clear();
            favoriteIds.addAll(ids);
            notifyDataSetChanged();
        }
    }

    public void submitCatalog(List<ProductoDto> newProducts, String query, @Nullable String category) {
        catalogProducts = newProducts;
        Set<Long> activeIds = new HashSet<>();
        for (ProductoDto product : catalogProducts) {
            activeIds.add(product.getId());
        }
        selectionState.retainProducts(activeIds);
        filterProducts(query, category);
    }

    public void filterProducts(String query, @Nullable String category) {
        List<ProductoDto> previousProducts = products;
        List<ProductoDto> filteredProducts = CatalogFilter.apply(catalogProducts, query, category);
        DiffUtil.DiffResult changes = DiffUtil.calculateDiff(new DiffUtil.Callback() {
            @Override
            public int getOldListSize() {
                return previousProducts.size();
            }

            @Override
            public int getNewListSize() {
                return filteredProducts.size();
            }

            @Override
            public boolean areItemsTheSame(int oldPosition, int newPosition) {
                return previousProducts.get(oldPosition).getId()
                        == filteredProducts.get(newPosition).getId();
            }

            @Override
            public boolean areContentsTheSame(int oldPosition, int newPosition) {
                return previousProducts.get(oldPosition) == filteredProducts.get(newPosition);
            }
        });
        products = filteredProducts;
        changes.dispatchUpdatesTo(this);
    }

    public boolean hasCatalogProducts() {
        return !catalogProducts.isEmpty();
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
        boolean favorite = favoriteIds.contains(product.getId());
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
            ProductImages.load(binding.productImage, product.getImagenUrl());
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
            ProductoDto product = products.get(position);
            long productId = product.getId();
            boolean favorite = !favoriteIds.contains(productId);
            if (favoriteListener.onFavoriteChange(product, favorite)) {
                if (favorite) {
                    favoriteIds.add(productId);
                } else {
                    favoriteIds.remove(productId);
                }
                notifyItemChanged(position);
            }
        }

        private void addToBasket() {
            int position = getBindingAdapterPosition();
            if (position == RecyclerView.NO_POSITION) {
                return;
            }

            ProductoDto product = products.get(position);
            int quantity = selectionState.getQuantity(product.getId());
            if (basketListener.onAddToBasket(product, quantity)) {
                selectionState.resetQuantity(product.getId());
                notifyItemChanged(position);
            }
        }
    }
}
