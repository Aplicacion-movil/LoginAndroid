package com.example.loginandroid.network;

import android.content.Context;

import androidx.annotation.Nullable;

import com.example.loginandroid.network.dto.CrearPedidoRequest;
import com.example.loginandroid.network.dto.CrearPedidoResponse;
import com.example.loginandroid.network.dto.HistorialPedidosResponse;
import com.example.loginandroid.network.dto.ProductosResponse;
import com.google.gson.Gson;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Punto de entrada asíncrono para catálogo, creación e historial de pedidos.
 * No accede ni modifica SQLite, por lo que un fallo remoto no bloquea el carrito local.
 */
public final class FreshMarketRepository {
    private final FreshMarketApi api;
    private final NetworkMonitor networkMonitor;
    private final Context appContext;
    private final Gson gson;

    public FreshMarketRepository(Context context) {
        this.api = ApiClient.getService();
        this.appContext = context.getApplicationContext();
        this.networkMonitor = new NetworkMonitor(appContext);
        this.gson = ApiClient.getGson();
    }

    @Nullable
    public Call<ProductosResponse> getCatalog(
            @Nullable String category,
            @Nullable String search,
            ApiCallback<ProductosResponse> callback
    ) {
        callback.onLoadingChanged(true);
        if (LocalNetworkAccess.isPermissionRequired(appContext)) {
            deliverError(callback, ApiError.of(ApiError.Type.LOCAL_NETWORK_PERMISSION));
            return null;
        }
        if (!networkMonitor.isNetworkAvailable()) {
            deliverError(callback, ApiError.of(ApiError.Type.NO_NETWORK));
            return null;
        }

        Call<ProductosResponse> call = api.getCatalog(emptyToNull(category), emptyToNull(search));
        call.enqueue(new Callback<ProductosResponse>() {
            @Override
            public void onResponse(
                    Call<ProductosResponse> request,
                    Response<ProductosResponse> response
            ) {
                if (!response.isSuccessful()) {
                    deliverError(callback, ApiErrorMapper.fromHttp(response, gson));
                    return;
                }

                ProductosResponse body = response.body();
                if (body == null || !body.isValid()) {
                    deliverError(callback, ApiError.invalidResponse(body == null ? null : body.getMensaje()));
                    return;
                }
                deliverSuccess(callback, body);
            }

            @Override
            public void onFailure(Call<ProductosResponse> request, Throwable error) {
                deliverFailure(request, error, callback);
            }
        });
        return call;
    }

    @Nullable
    public Call<CrearPedidoResponse> createOrder(
            CrearPedidoRequest order,
            ApiCallback<CrearPedidoResponse> callback
    ) {
        callback.onLoadingChanged(true);
        if (LocalNetworkAccess.isPermissionRequired(appContext)) {
            deliverError(callback, ApiError.of(ApiError.Type.LOCAL_NETWORK_PERMISSION));
            return null;
        }
        if (!networkMonitor.isNetworkAvailable()) {
            deliverError(callback, ApiError.of(ApiError.Type.NO_NETWORK));
            return null;
        }

        Call<CrearPedidoResponse> call = api.createOrder(order);
        call.enqueue(new Callback<CrearPedidoResponse>() {
            @Override
            public void onResponse(
                    Call<CrearPedidoResponse> request,
                    Response<CrearPedidoResponse> response
            ) {
                if (!response.isSuccessful()) {
                    deliverError(callback, ApiErrorMapper.fromHttp(response, gson));
                    return;
                }

                CrearPedidoResponse body = response.body();
                if ((response.code() != 200 && response.code() != 201)
                        || body == null || !body.isValid()) {
                    deliverError(callback, ApiError.invalidResponse(body == null ? null : body.getMensaje()));
                    return;
                }
                deliverSuccess(callback, body);
            }

            @Override
            public void onFailure(Call<CrearPedidoResponse> request, Throwable error) {
                deliverFailure(request, error, callback);
            }
        });
        return call;
    }

    @Nullable
    public Call<HistorialPedidosResponse> getOrderHistory(
            @Nullable String customer,
            ApiCallback<HistorialPedidosResponse> callback
    ) {
        callback.onLoadingChanged(true);
        if (LocalNetworkAccess.isPermissionRequired(appContext)) {
            deliverError(callback, ApiError.of(ApiError.Type.LOCAL_NETWORK_PERMISSION));
            return null;
        }
        if (!networkMonitor.isNetworkAvailable()) {
            deliverError(callback, ApiError.of(ApiError.Type.NO_NETWORK));
            return null;
        }

        Call<HistorialPedidosResponse> call = api.getOrderHistory(emptyToNull(customer));
        call.enqueue(new Callback<HistorialPedidosResponse>() {
            @Override
            public void onResponse(
                    Call<HistorialPedidosResponse> request,
                    Response<HistorialPedidosResponse> response
            ) {
                if (!response.isSuccessful()) {
                    deliverError(callback, ApiErrorMapper.fromHttp(response, gson));
                    return;
                }

                HistorialPedidosResponse body = response.body();
                if (body == null || !body.isValid()) {
                    deliverError(callback, ApiError.invalidResponse(body == null ? null : body.getMensaje()));
                    return;
                }
                deliverSuccess(callback, body);
            }

            @Override
            public void onFailure(Call<HistorialPedidosResponse> request, Throwable error) {
                deliverFailure(request, error, callback);
            }
        });
        return call;
    }

    private static String emptyToNull(@Nullable String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private static <T> void deliverSuccess(ApiCallback<T> callback, T data) {
        callback.onLoadingChanged(false);
        callback.onSuccess(data);
    }

    private static <T> void deliverError(ApiCallback<T> callback, ApiError error) {
        callback.onLoadingChanged(false);
        callback.onError(error);
    }

    private static <T> void deliverFailure(
            Call<?> call,
            Throwable error,
            ApiCallback<T> callback
    ) {
        callback.onLoadingChanged(false);
        if (!call.isCanceled()) {
            callback.onError(ApiErrorMapper.fromFailure(error));
        }
    }
}
