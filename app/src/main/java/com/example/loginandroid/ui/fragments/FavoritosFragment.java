package com.example.loginandroid.ui.fragments;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.loginandroid.R;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.databinding.FragmentFavoritosBinding;
import com.example.loginandroid.model.ProductoFavorito;
import com.example.loginandroid.ui.adapters.FavoritosAdapter;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

public final class FavoritosFragment extends Fragment {
    private FragmentFavoritosBinding binding;
    private LocalBasketDDBBHandler database;
    private FavoritosAdapter adapter;

    public FavoritosFragment() {
        super(R.layout.fragment_favoritos);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentFavoritosBinding.bind(view);
        database = new LocalBasketDDBBHandler(requireContext().getApplicationContext());
        adapter = new FavoritosAdapter(this::addToBasket, this::removeFavorite);
        binding.favoritesList.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        try {
            List<ProductoFavorito> products = database.getFavorites();
            adapter.submitProducts(products);
            binding.favoritesList.setVisibility(products.isEmpty() ? View.GONE : View.VISIBLE);
            binding.favoritesState.setText(R.string.favorites_empty);
            binding.favoritesState.setVisibility(products.isEmpty() ? View.VISIBLE : View.GONE);
        } catch (RuntimeException error) {
            binding.favoritesList.setVisibility(View.GONE);
            binding.favoritesState.setText(R.string.favorites_load_error);
            binding.favoritesState.setVisibility(View.VISIBLE);
        }
    }

    private void addToBasket(ProductoFavorito product) {
        BasketActions.addProduct(
                this, database, product.getId(), product.getNombre(),
                product.getPrecio(), 1, product.getImagenUrl()
        );
    }

    private void removeFavorite(ProductoFavorito product) {
        try {
            database.setFavorite(product, false);
        } catch (RuntimeException error) {
            Snackbar.make(binding.getRoot(), R.string.favorites_save_error, Snackbar.LENGTH_LONG).show();
            return;
        }
        loadFavorites();
    }

    @Override
    public void onDestroyView() {
        binding.favoritesList.setAdapter(null);
        database.close();
        binding = null;
        super.onDestroyView();
    }
}
