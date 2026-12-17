package com.example.loginandroid.network;

import android.content.Context;
import android.content.pm.PackageManager;
import android.net.InetAddresses;
import android.os.Build;

import java.net.Inet6Address;
import java.net.InetAddress;

import okhttp3.HttpUrl;

/** Permiso de red local para la URL configurada en FreshMarket. */
public final class LocalNetworkAccess {
    public static final String PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";

    private LocalNetworkAccess() {
    }

    public static boolean isPermissionRequired(Context context) {
        return Build.VERSION.SDK_INT >= 37
                && isLanHost(HttpUrl.get(ApiConfig.DEFAULT_BASE_URL).host())
                && context.checkSelfPermission(PERMISSION) != PackageManager.PERMISSION_GRANTED;
    }

    @androidx.annotation.RequiresApi(29)
    private static boolean isLanHost(String host) {
        if (host.endsWith(".local") || host.endsWith(".local.")) {
            return true;
        }
        if (!InetAddresses.isNumericAddress(host)) {
            return false;
        }
        InetAddress address = InetAddresses.parseNumericAddress(host);
        return address.isSiteLocalAddress()
                || address.isLinkLocalAddress()
                || address instanceof Inet6Address && (address.getAddress()[0] & 0xFE) == 0xFC;
    }
}
