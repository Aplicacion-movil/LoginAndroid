package com.example.loginandroid.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;

/** Comprueba si hay una red activa antes de iniciar una petición. */
final class NetworkMonitor {
    private final ConnectivityManager connectivityManager;

    NetworkMonitor(Context context) {
        connectivityManager = context.getApplicationContext()
                .getSystemService(ConnectivityManager.class);
    }

    boolean isNetworkAvailable() {
        if (connectivityManager == null) {
            return false;
        }

        Network activeNetwork = connectivityManager.getActiveNetwork();
        if (activeNetwork == null) {
            return false;
        }

        NetworkCapabilities capabilities =
                connectivityManager.getNetworkCapabilities(activeNetwork);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
