package com.example.loginandroid.network;

import com.example.loginandroid.BuildConfig;

/** Configuración del backend PHP de FreshMarket. */
public final class ApiConfig {
    public static final String EMULATOR_BASE_URL = "http://10.0.2.2/freshmarket_api/";
    public static final String DEFAULT_BASE_URL = BuildConfig.FRESHMARKET_BASE_URL;

    private ApiConfig() {
    }
}
