package com.example.loginandroid.ui.fragments;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.loginandroid.R;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.model.BasketTotals;
import com.example.loginandroid.model.ItemCarrito;
import com.example.loginandroid.network.ApiCallback;
import com.example.loginandroid.network.ApiError;
import com.example.loginandroid.network.FreshMarketRepository;
import com.example.loginandroid.network.dto.CrearPedidoRequest;
import com.example.loginandroid.network.dto.CrearPedidoResponse;
import com.example.loginandroid.network.dto.LineaPedidoRequest;

import java.util.ArrayList;
import java.util.List;

public final class ConfirmBasketViewModel extends AndroidViewModel {
    final MutableLiveData<State> state = new MutableLiveData<>(new State(false, null, 0, false));

    public ConfirmBasketViewModel(@NonNull Application application) {
        super(application);
    }

    void submit(String customer, String address, List<ItemCarrito> products) {
        State current = state.getValue();
        if (current.sending || current.orderId > 0 || products.isEmpty()) {
            return;
        }
        List<LineaPedidoRequest> lines = new ArrayList<>();
        for (ItemCarrito product : products) {
            lines.add(new LineaPedidoRequest(product.getProductId(), product.getQuantity(),
                    BasketTotals.unitPrice(product).doubleValue()));
        }
        CrearPedidoRequest order = new CrearPedidoRequest(customer, address,
                new BasketTotals(products).total.doubleValue(), lines);

        state.setValue(new State(true, null, 0, false));
        try {
            new FreshMarketRepository(getApplication()).createOrder(order, new ApiCallback<CrearPedidoResponse>() {
                @Override
                public void onSuccess(CrearPedidoResponse data) {
                    boolean updated = false;
                    try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(getApplication())) {
                        database.removeOrderedItems(products);
                        updated = true;
                    } catch (RuntimeException error) {
                        // The server already created the order. Report the local error without resending.
                    }
                    state.setValue(new State(false, null, data.getPedidoId(), updated));
                }

                @Override
                public void onError(ApiError error) {
                    state.setValue(new State(false, error.getUserMessage(getApplication()), 0, false));
                }
            });
        } catch (RuntimeException error) {
            state.setValue(new State(false, getApplication().getString(R.string.basket_order_send_error), 0, false));
        }
    }

    static final class State {
        final boolean sending;
        final String error;
        final long orderId;
        final boolean basketUpdated;

        State(boolean sending, String error, long orderId, boolean basketUpdated) {
            this.sending = sending;
            this.error = error;
            this.orderId = orderId;
            this.basketUpdated = basketUpdated;
        }
    }
}
