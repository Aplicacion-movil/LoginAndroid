package com.example.loginandroid.ui.fragments;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.loginandroid.MainActivity;
import com.example.loginandroid.R;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.databinding.FragmentCarritoBinding;
import com.example.loginandroid.model.BasketTotals;
import com.example.loginandroid.model.ItemCarrito;
import com.example.loginandroid.ui.adapters.BasketAdapter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.Collections;
import java.util.List;

import static com.example.loginandroid.ui.adapters.PedidoUiFormatter.formatCurrency;

public class CarritoFragment extends Fragment {
    private FragmentCarritoBinding binding;
    private BasketAdapter adapter;

    public CarritoFragment() {
        super(R.layout.fragment_carrito);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding = FragmentCarritoBinding.bind(view);

        adapter = new BasketAdapter(this::updateQuantity);
        binding.basketItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.basketItems.setAdapter(adapter);

        binding.clearBasketButton.setOnClickListener(ignored -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.basket_clear_title)
                .setMessage(R.string.basket_clear_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.basket_clear, (dialog, button) -> clearBasket())
                .show());
        binding.confirmButton.setOnClickListener(ignored -> {
            if (adapter.getItemCount() > 0
                    && getChildFragmentManager().findFragmentByTag(ConfirmBasketDialog.TAG) == null) {
                new ConfirmBasketDialog().showNow(getChildFragmentManager(), ConfirmBasketDialog.TAG);
            }
        });
        getChildFragmentManager().setFragmentResultListener(
                ConfirmBasketDialog.TAG, getViewLifecycleOwner(), (key, result) -> {
                    refreshBasket();
                    long orderId = result.getLong(ConfirmBasketDialog.ORDER_ID);
                    int message = result.getBoolean(ConfirmBasketDialog.BASKET_UPDATED)
                            ? R.string.basket_order_success : R.string.basket_order_cleanup_error;
                    showNotice(getString(message, orderId), Snackbar.LENGTH_LONG);
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshBasket();
    }

    @Override
    public void onDestroyView() {
        binding.basketItems.setAdapter(null);
        binding = null;
        adapter = null;
        super.onDestroyView();
    }

    private void updateQuantity(ItemCarrito product, int quantity) {
        try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(requireContext())) {
            database.setBasketQuantity(product.getId(), quantity);
        } catch (RuntimeException error) {
            showNotice(getString(R.string.basket_update_error), Snackbar.LENGTH_LONG);
        }
        refreshBasket();
    }

    private void clearBasket() {
        try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(requireContext())) {
            database.clearBasket();
        } catch (RuntimeException error) {
            showNotice(getString(R.string.basket_clear_error), Snackbar.LENGTH_LONG);
            return;
        }
        refreshBasket();
        showNotice(getString(R.string.basket_clear_success), Snackbar.LENGTH_SHORT);
    }

    private void showNotice(CharSequence message, int duration) {
        Snackbar.make(binding.getRoot(), message, duration)
                .setAnchorView(R.id.bottomNavigation)
                .show();
    }

    private void refreshBasket() {
        try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(requireContext())) {
            List<ItemCarrito> products = database.getItems();
            int quantity = 0;
            for (ItemCarrito product : products) {
                quantity += product.getQuantity();
            }
            adapter.setProducts(products);
            boolean empty = products.isEmpty();
            binding.basketItems.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.checkoutPanel.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.clearBasketButton.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.basketStatus.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.basketStatus.setText(R.string.empty_basket_message);
            binding.itemsCount.setText(getResources().getQuantityString(
                    R.plurals.basket_items_count, quantity, quantity));

            BasketTotals amounts = new BasketTotals(products);
            binding.basketBase.setText(formatCurrency(amounts.base.doubleValue()));
            binding.basketVat.setText(formatCurrency(amounts.vat.doubleValue()));
            binding.basketTotal.setText(formatCurrency(amounts.total.doubleValue()));
            getParentFragmentManager().setFragmentResult(MainActivity.REQUEST_BASKET_CHANGED, Bundle.EMPTY);
        } catch (RuntimeException error) {
            adapter.setProducts(Collections.emptyList());
            binding.basketItems.setVisibility(View.GONE);
            binding.checkoutPanel.setVisibility(View.GONE);
            binding.clearBasketButton.setVisibility(View.GONE);
            binding.basketStatus.setText(R.string.basket_load_error);
            binding.basketStatus.setVisibility(View.VISIBLE);
        }
    }
}
