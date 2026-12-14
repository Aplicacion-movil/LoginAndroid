package com.example.loginandroid.network;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Construye un único cliente Retrofit para toda la aplicación. */
public final class ApiClient {
    private static final long CONNECT_TIMEOUT_SECONDS = 10;
    private static final long READ_TIMEOUT_SECONDS = 15;
    private static final Gson GSON = new GsonBuilder().create();

    private static volatile FreshMarketApi service;

    private ApiClient() {
    }

    public static FreshMarketApi getService() {
        if (service == null) {
            synchronized (ApiClient.class) {
                if (service == null) {
                    service = create(ApiConfig.DEFAULT_BASE_URL);
                }
            }
        }
        return service;
    }

    public static FreshMarketApi create(String baseUrl) {
        OkHttpClient httpClient = new OkHttpClient.Builder()
                .connectTimeout(CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(httpClient)
                .addConverterFactory(GsonConverterFactory.create(GSON).withStreaming())
                .build();

        return retrofit.create(FreshMarketApi.class);
    }

    static Gson getGson() {
        return GSON;
    }
}
