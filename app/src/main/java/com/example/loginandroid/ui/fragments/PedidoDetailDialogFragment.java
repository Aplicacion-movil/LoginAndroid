package com.example.loginandroid.ui.fragments;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.loginandroid.R;
import com.example.loginandroid.databinding.DialogPedidoDetailBinding;
import com.example.loginandroid.network.dto.PedidoDto;
import com.example.loginandroid.ui.adapters.PedidoLineasAdapter;
import com.example.loginandroid.ui.adapters.PedidoUiFormatter;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;

/** Diálogo con el desglose completo de un pedido. */
public final class PedidoDetailDialogFragment extends DialogFragment {
    private static final String ARG_ORDER_JSON = "order_json";

    public static PedidoDetailDialogFragment newInstance(PedidoDto order) {
        PedidoDetailDialogFragment fragment = new PedidoDetailDialogFragment();
        Bundle arguments = new Bundle();
        arguments.putString(ARG_ORDER_JSON, new Gson().toJson(order));
        fragment.setArguments(arguments);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        String orderJson = requireArguments().getString(ARG_ORDER_JSON);
        PedidoDto order = new Gson().fromJson(orderJson, PedidoDto.class);
        DialogPedidoDetailBinding binding = DialogPedidoDetailBinding.inflate(getLayoutInflater());

        binding.detailDate.setText(PedidoUiFormatter.formatDate(order.getFechaPedido()));
        binding.detailCustomer.setText(getString(
                R.string.order_customer,
                order.getClienteNombre()
        ));
        binding.detailAddress.setText(getString(
                R.string.order_address,
                order.getDireccion()
        ));
        binding.detailItems.setText(getResources().getQuantityString(
                R.plurals.order_item_count,
                order.getNumeroArticulos(),
                order.getNumeroArticulos()
        ));
        binding.detailTotal.setText(getString(
                R.string.order_total,
                PedidoUiFormatter.formatCurrency(order.getTotal())
        ));
        binding.detailLines.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.detailLines.setAdapter(new PedidoLineasAdapter(order.getLineas()));

        return new MaterialAlertDialogBuilder(requireContext())
                .setTitle(getString(R.string.order_id, order.getId()))
                .setView(binding.getRoot())
                .setPositiveButton(R.string.dialog_close, null)
                .create();
    }
}
