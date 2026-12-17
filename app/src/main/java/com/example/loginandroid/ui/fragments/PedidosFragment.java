package com.example.loginandroid.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.loginandroid.MainActivity;
import com.example.loginandroid.R;
import com.example.loginandroid.databinding.FragmentPedidosBinding;
import com.example.loginandroid.network.ApiCallback;
import com.example.loginandroid.network.ApiError;
import com.example.loginandroid.network.FreshMarketRepository;
import com.example.loginandroid.network.dto.HistorialPedidosResponse;
import com.example.loginandroid.network.dto.PedidoDto;
import com.example.loginandroid.ui.adapters.PedidosAdapter;

import retrofit2.Call;

/** Historial remoto de pedidos, actualizado cada vez que la pantalla vuelve a primer plano. */
public final class PedidosFragment extends Fragment {
    private static final String DETAIL_DIALOG_TAG = "order_detail";

    private FragmentPedidosBinding binding;
    private FreshMarketRepository repository;
    private PedidosAdapter adapter;
    private Call<HistorialPedidosResponse> historyRequest;

    public PedidosFragment() {
        super(R.layout.fragment_pedidos);
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentPedidosBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new FreshMarketRepository(requireContext().getApplicationContext());
        adapter = new PedidosAdapter(this::showOrderDetail);
        binding.ordersList.setAdapter(adapter);
        binding.ordersRetryButton.setOnClickListener(ignored -> {
            if (!((MainActivity) requireActivity()).requestLocalNetworkAccess()) {
                loadHistory();
            }
        });
        getParentFragmentManager().setFragmentResultListener(
                MainActivity.REQUEST_NETWORK_GRANTED, getViewLifecycleOwner(), (key, result) -> loadHistory());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHistory();
    }

    public void loadHistory() {
        if (historyRequest != null) {
            historyRequest.cancel();
        }

        historyRequest = repository.getOrderHistory(null, new ApiCallback<HistorialPedidosResponse>() {
            @Override
            public void onLoadingChanged(boolean loading) {
                if (binding == null) {
                    return;
                }
                binding.ordersProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
                if (loading) {
                    binding.ordersList.setVisibility(View.GONE);
                    binding.ordersStateContainer.setVisibility(View.GONE);
                }
            }

            @Override
            public void onSuccess(HistorialPedidosResponse response) {
                if (binding == null) {
                    return;
                }
                adapter.submitOrders(response.getPedidos());
                if (response.getPedidos().isEmpty()) {
                    showState(getString(R.string.orders_empty), false);
                } else {
                    binding.ordersStateContainer.setVisibility(View.GONE);
                    binding.ordersList.setVisibility(View.VISIBLE);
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
        binding.ordersList.setVisibility(View.GONE);
        binding.ordersStateContainer.setVisibility(View.VISIBLE);
        binding.ordersStateMessage.setText(message);
        binding.ordersRetryButton.setVisibility(allowRetry ? View.VISIBLE : View.GONE);
    }

    private void showOrderDetail(PedidoDto order) {
        if (getChildFragmentManager().findFragmentByTag(DETAIL_DIALOG_TAG) == null) {
            PedidoDetailDialogFragment.newInstance(order)
                    .show(getChildFragmentManager(), DETAIL_DIALOG_TAG);
        }
    }

    @Override
    public void onDestroyView() {
        if (historyRequest != null) {
            historyRequest.cancel();
        }
        binding = null;
        super.onDestroyView();
    }
}
