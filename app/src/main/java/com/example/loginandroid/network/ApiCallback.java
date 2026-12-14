package com.example.loginandroid.network;

/** Resultado asíncrono de una operación contra la API. */
public interface ApiCallback<T> {
    default void onLoadingChanged(boolean loading) {
        // Las pantallas pueden sobrescribirlo para mostrar u ocultar un ProgressBar.
    }

    void onSuccess(T data);

    void onError(ApiError error);
}
