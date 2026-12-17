package com.example.loginandroid.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;

import com.example.loginandroid.MainActivity;
import com.example.loginandroid.R;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.databinding.FragmentCatalogoBinding;
import com.example.loginandroid.model.ProductoFavorito;
import com.example.loginandroid.network.ApiCallback;
import com.example.loginandroid.network.ApiError;
import com.example.loginandroid.network.FreshMarketRepository;
import com.example.loginandroid.network.dto.ProductoDto;
import com.example.loginandroid.network.dto.ProductosResponse;
import com.example.loginandroid.ui.adapters.CatalogoAdapter;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;

/** Pantalla que consulta productos.php y permite añadir productos a SQLite. */
public final class CatalogoFragment extends Fragment {
    private static final String STATE_QUERY = "catalog_query";
    private static final String STATE_CATEGORY = "catalog_category";

    private FragmentCatalogoBinding binding;
    private FreshMarketRepository repository;
    private LocalBasketDDBBHandler basketDatabase;
    private CatalogoAdapter adapter;
    private Call<ProductosResponse> catalogRequest;
    private boolean catalogLoaded;
    private String searchQuery = "";
    @Nullable private String selectedCategory;

    public CatalogoFragment() {
        super(R.layout.fragment_catalogo);
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentCatalogoBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new FreshMarketRepository(requireContext().getApplicationContext());
        basketDatabase = new LocalBasketDDBBHandler(requireContext().getApplicationContext());
        adapter = new CatalogoAdapter(this::addToBasket, this::setFavorite);
        binding.catalogList.setAdapter(adapter);
        binding.catalogRetryButton.setOnClickListener(ignored -> {
            if (!((MainActivity) requireActivity()).requestLocalNetworkAccess()) {
                loadCatalog();
            }
        });
        getParentFragmentManager().setFragmentResultListener(
                MainActivity.REQUEST_NETWORK_GRANTED, getViewLifecycleOwner(), (key, result) -> loadCatalog());
        binding.catalogClearFiltersButton.setOnClickListener(ignored -> clearFilters());

        if (savedInstanceState != null) {
            searchQuery = savedInstanceState.getString(STATE_QUERY, "");
            selectedCategory = savedInstanceState.getString(STATE_CATEGORY);
        }
        binding.catalogSearch.setSaveFromParentEnabled(false);
        binding.catalogSearch.setQuery(searchQuery, false);
        binding.catalogSearch.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                binding.catalogSearch.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                searchQuery = newText;
                applyFilters();
                return true;
            }
        });

        loadCatalog();
    }

    @Override
    public void onResume() {
        super.onResume();
        try {
            adapter.setFavoriteIds(basketDatabase.getFavoriteIds());
        } catch (RuntimeException error) {
            Snackbar.make(binding.getRoot(), R.string.favorites_load_error, Snackbar.LENGTH_LONG).show();
        }
    }

    private void loadCatalog() {
        if (catalogRequest != null) {
            catalogRequest.cancel();
        }
        catalogLoaded = false;

        catalogRequest = repository.getCatalog(null, null, new ApiCallback<ProductosResponse>() {
            @Override
            public void onLoadingChanged(boolean loading) {
                if (binding == null) {
                    return;
                }
                binding.catalogProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
                if (loading) {
                    binding.catalogFilters.setVisibility(View.GONE);
                    binding.catalogList.setVisibility(View.GONE);
                    binding.catalogStateContainer.setVisibility(View.GONE);
                }
            }

            @Override
            public void onSuccess(ProductosResponse response) {
                if (binding == null) {
                    return;
                }
                List<ProductoDto> products = response.getProductos();
                configureCategories(products);
                adapter.submitCatalog(products, searchQuery, selectedCategory);
                catalogLoaded = true;
                binding.catalogFilters.setVisibility(products.isEmpty() ? View.GONE : View.VISIBLE);
                renderResults();
            }

            @Override
            public void onError(ApiError error) {
                if (binding != null) {
                    showState(error.getUserMessage(requireContext()), binding.catalogRetryButton);
                }
            }
        });
    }

    private void configureCategories(List<ProductoDto> products) {
        Set<String> distinctCategories = new LinkedHashSet<>();
        for (ProductoDto product : products) {
            distinctCategories.add(product.getCategoria());
        }

        List<String> categories = new ArrayList<>(distinctCategories);
        int selectedPosition = categories.indexOf(selectedCategory) + 1;
        if (selectedPosition == 0) {
            selectedCategory = null;
        }
        categories.add(0, getString(R.string.catalog_all_categories));

        ArrayAdapter<String> options = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, categories
        );
        options.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.catalogCategory.setOnItemSelectedListener(null);
        binding.catalogCategory.setAdapter(options);
        binding.catalogCategory.setSelection(selectedPosition);
        binding.catalogCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = position == 0 ? null : categories.get(position);
                applyFilters();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void clearFilters() {
        selectedCategory = null;
        binding.catalogCategory.setSelection(0);
        binding.catalogSearch.setQuery("", false);
        binding.catalogSearch.clearFocus();
        applyFilters();
    }

    private void applyFilters() {
        if (catalogLoaded) {
            adapter.filterProducts(searchQuery, selectedCategory);
            renderResults();
        }
    }

    private void renderResults() {
        if (!adapter.hasCatalogProducts()) {
            showState(getString(R.string.catalog_empty), null);
        } else if (adapter.getItemCount() == 0) {
            showState(getString(R.string.catalog_no_matches), binding.catalogClearFiltersButton);
        } else {
            binding.catalogStateContainer.setVisibility(View.GONE);
            binding.catalogList.setVisibility(View.VISIBLE);
        }
    }

    private void showState(String message, @Nullable View action) {
        binding.catalogList.setVisibility(View.GONE);
        binding.catalogStateContainer.setVisibility(View.VISIBLE);
        binding.catalogStateMessage.setText(message);
        binding.catalogRetryButton.setVisibility(action == binding.catalogRetryButton ? View.VISIBLE : View.GONE);
        binding.catalogClearFiltersButton.setVisibility(
                action == binding.catalogClearFiltersButton ? View.VISIBLE : View.GONE
        );
    }

    private boolean addToBasket(ProductoDto product, int quantity) {
        return BasketActions.addProduct(
                this, basketDatabase, product.getId(), product.getNombre(),
                product.getPrecio(), quantity, product.getImagenUrl()
        );
    }

    private boolean setFavorite(ProductoDto product, boolean favorite) {
        try {
            basketDatabase.setFavorite(new ProductoFavorito(
                    product.getId(), product.getNombre(), product.getPrecio(),
                    product.getCategoria(), product.getImagenUrl()
            ), favorite);
            return true;
        } catch (RuntimeException error) {
            Snackbar.make(binding.getRoot(), R.string.favorites_save_error, Snackbar.LENGTH_LONG).show();
            return false;
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_QUERY, searchQuery);
        outState.putString(STATE_CATEGORY, selectedCategory);
    }

    @Override
    public void onDestroyView() {
        if (catalogRequest != null) {
            catalogRequest.cancel();
        }
        if (basketDatabase != null) {
            basketDatabase.close();
        }
        binding = null;
        super.onDestroyView();
    }
}
