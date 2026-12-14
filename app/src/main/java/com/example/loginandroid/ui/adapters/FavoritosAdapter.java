package com.example.loginandroid.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.R;
import com.example.loginandroid.databinding.ItemFavoritoBinding;
import com.example.loginandroid.model.ProductoFavorito;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

public final class FavoritosAdapter extends RecyclerView.Adapter<FavoritosAdapter.FavoriteViewHolder> {
    private List<ProductoFavorito> products = Collections.emptyList();
    private final Consumer<ProductoFavorito> addToBasket;
    private final Consumer<ProductoFavorito> removeFavorite;

    public FavoritosAdapter(Consumer<ProductoFavorito> addToBasket, Consumer<ProductoFavorito> removeFavorite) {
        this.addToBasket = addToBasket;
        this.removeFavorite = removeFavorite;
        setHasStableIds(true);
    }

    public void submitProducts(List<ProductoFavorito> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    @Override
    public long getItemId(int position) {
        return products.get(position).getId();
    }

    @NonNull
    @Override
    public FavoriteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FavoriteViewHolder(ItemFavoritoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        ));
    }

    @Override
    public void onBindViewHolder(@NonNull FavoriteViewHolder holder, int position) {
        ProductoFavorito product = products.get(position);
        ItemFavoritoBinding binding = holder.binding;
        binding.favoriteName.setText(product.getNombre());
        binding.favoriteCategory.setText(product.getCategoria());
        binding.favoritePrice.setText(PedidoUiFormatter.formatCurrency(product.getPrecio()));
        binding.favoriteImage.setContentDescription(binding.getRoot().getContext().getString(
                R.string.catalog_product_image, product.getNombre()
        ));
        ProductImages.load(binding.favoriteImage, product.getImagenUrl());
    }

    final class FavoriteViewHolder extends RecyclerView.ViewHolder {
        private final ItemFavoritoBinding binding;

        FavoriteViewHolder(ItemFavoritoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.favoriteAdd.setOnClickListener(ignored -> runAction(addToBasket));
            binding.favoriteRemove.setOnClickListener(ignored -> runAction(removeFavorite));
        }

        private void runAction(Consumer<ProductoFavorito> action) {
            int position = getBindingAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                action.accept(products.get(position));
            }
        }
    }
}
