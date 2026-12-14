package com.example.loginandroid.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.loginandroid.LocalBasketActivity;
import com.example.loginandroid.R;
import com.example.loginandroid.bottomMenu;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.databinding.FragmentCatalogoBinding;
import com.example.loginandroid.network.ApiCallback;
import com.example.loginandroid.network.ApiError;
import com.example.loginandroid.network.FreshMarketRepository;
import com.example.loginandroid.network.dto.ProductoDto;
import com.example.loginandroid.network.dto.ProductosResponse;
import com.example.loginandroid.ui.adapters.CatalogoAdapter;
import com.google.android.material.snackbar.Snackbar;

import retrofit2.Call;

/** Pantalla que consulta productos.php y permite añadir productos a SQLite. */
public final class CatalogoFragment extends Fragment {
    private FragmentCatalogoBinding binding;
    private FreshMarketRepository repository;
    private LocalBasketDDBBHandler basketDatabase;
    private CatalogoAdapter adapter;
    private Call<ProductosResponse> catalogRequest;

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
        adapter = new CatalogoAdapter(this::addToBasket);
        binding.catalogList.setAdapter(adapter);
        binding.catalogRetryButton.setOnClickListener(ignored -> loadCatalog());

        loadCatalog();
    }

    private void loadCatalog() {
        if (catalogRequest != null) {
            catalogRequest.cancel();
        }

        catalogRequest = repository.getCatalog(null, null, new ApiCallback<ProductosResponse>() {
            @Override
            public void onLoadingChanged(boolean loading) {
                if (binding == null) {
                    return;
                }
                binding.catalogProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
                if (loading) {
                    binding.catalogList.setVisibility(View.GONE);
                    binding.catalogStateContainer.setVisibility(View.GONE);
                }
            }

            @Override
            public void onSuccess(ProductosResponse response) {
                if (binding == null) {
                    return;
                }
                adapter.submitProducts(response.getProductos());
                if (response.getProductos().isEmpty()) {
                    showState(getString(R.string.catalog_empty), false);
                } else {
                    binding.catalogStateContainer.setVisibility(View.GONE);
                    binding.catalogList.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(ApiError error) {
                if (binding != null) {
                    showState(error.getUserMessage(requireContext()), true);
                }
            }
        });
    }

    private void showState(String message, boolean allowRetry) {
        binding.catalogList.setVisibility(View.GONE);
        binding.catalogStateContainer.setVisibility(View.VISIBLE);
        binding.catalogStateMessage.setText(message);
        binding.catalogRetryButton.setVisibility(allowRetry ? View.VISIBLE : View.GONE);
    }

    private boolean addToBasket(ProductoDto product, int quantity) {
        try {
            basketDatabase.addOrAccumulateItem(
                    product.getId(),
                    product.getNombre(),
                    product.getPrecio(),
                    quantity,
                    product.getImagenUrl()
            );

            Snackbar.make(
                            binding.getRoot(),
                            getString(
                                    R.string.catalog_added_to_basket,
                                    quantity,
                                    product.getNombre()
                            ),
                            Snackbar.LENGTH_LONG
                    )
                    .setAction(R.string.catalog_view_basket, ignored -> startActivity(
                            new Intent(requireContext(), LocalBasketActivity.class)
                    ))
                    .show();

            getParentFragmentManager().setFragmentResult(
                    bottomMenu.REQUEST_BASKET_CHANGED,
                    Bundle.EMPTY
            );
            return true;
        } catch (RuntimeException error) {
            Snackbar.make(
                    binding.getRoot(),
                    R.string.catalog_add_error,
                    Snackbar.LENGTH_LONG
            ).show();
            return false;
        }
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
