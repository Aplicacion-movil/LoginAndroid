package com.example.loginandroid.ui.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.loginandroid.R;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.databinding.DialogConfirmBasketBinding;
import com.example.loginandroid.model.BasketTotals;
import com.example.loginandroid.model.ItemCarrito;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static com.example.loginandroid.ui.adapters.PedidoUiFormatter.formatCurrency;

public final class ConfirmBasketDialog extends DialogFragment {
    public static final String TAG = "confirm_basket";
    public static final String ORDER_ID = "order_id";
    public static final String BASKET_UPDATED = "basket_updated";

    private ConfirmBasketViewModel model;
    private DialogConfirmBasketBinding binding;
    private List<ItemCarrito> products;
    private int basketError;
    private Snackbar notice;

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        model = new ViewModelProvider(this).get(ConfirmBasketViewModel.class);
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        binding = DialogConfirmBasketBinding.inflate(LayoutInflater.from(builder.getContext()));
        try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(requireContext())) {
            products = database.getItems();
            if (products.isEmpty()) {
                basketError = R.string.empty_basket_message;
            }
        } catch (RuntimeException error) {
            products = Collections.emptyList();
            basketError = R.string.basket_load_error;
        }
        binding.orderTotal.setText(getString(R.string.order_total,
                formatCurrency(new BasketTotals(products).total.doubleValue())));

        AlertDialog dialog = builder
                .setTitle(R.string.confirm_basket_title)
                .setView(binding.getRoot())
                .setNegativeButton(R.string.btn_cancel_order, null)
                .setPositiveButton(R.string.btn_confirm_order, null)
                .create();
        model.state.observe(this, state -> render(dialog, state));
        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        AlertDialog dialog = (AlertDialog) requireDialog();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> submit());
    }

    private void submit() {
        String customer = binding.customer.getText() == null ? "" : binding.customer.getText().toString().trim();
        String address = binding.address.getText() == null ? "" : binding.address.getText().toString().trim();
        // PHP validates the length in UTF-8 bytes.
        boolean customerValid = !customer.isEmpty() && customer.getBytes(StandardCharsets.UTF_8).length <= 100;
        boolean addressValid = !address.isEmpty() && address.getBytes(StandardCharsets.UTF_8).length <= 200;
        binding.customerField.setError(customerValid ? null : getString(R.string.basket_customer_error));
        binding.addressField.setError(addressValid ? null : getString(R.string.basket_address_error));
        if (customerValid && addressValid && !products.isEmpty()) {
            model.submit(customer, address, products);
        }
    }

    private void render(AlertDialog dialog, ConfirmBasketViewModel.State state) {
        if (notice != null) {
            notice.dismiss();
            notice = null;
        }
        if (state.orderId > 0) {
            Bundle result = new Bundle();
            result.putLong(ORDER_ID, state.orderId);
            result.putBoolean(BASKET_UPDATED, state.basketUpdated);
            getParentFragmentManager().setFragmentResult(TAG, result);
            dismiss();
            return;
        }

        boolean editable = !state.sending && basketError == 0;
        setCancelable(!state.sending);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(!state.sending);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(editable);
        binding.customerField.setEnabled(editable);
        binding.addressField.setEnabled(editable);
        binding.progress.setVisibility(state.sending ? View.VISIBLE : View.GONE);
        String message = basketError == 0 ? state.error : getString(basketError);
        if (message != null) {
            notice = Snackbar.make(binding.getRoot(), message, Snackbar.LENGTH_LONG);
            notice.show();
        }
    }
}
