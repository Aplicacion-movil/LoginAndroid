package com.example.loginandroid.network;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.loginandroid.R;

/** Error de red normalizado para que la interfaz nunca dependa de excepciones técnicas. */
public final class ApiError {
    public enum Type {
        NO_NETWORK,
        LOCAL_NETWORK_PERMISSION,
        TIMEOUT,
        SERVER_UNREACHABLE,
        HTTP,
        INVALID_RESPONSE,
        UNKNOWN
    }

    private final Type type;
    private final int httpStatus;
    private final String serverMessage;

    private ApiError(Type type, int httpStatus, @Nullable String serverMessage) {
        this.type = type;
        this.httpStatus = httpStatus;
        this.serverMessage = serverMessage;
    }

    public static ApiError of(Type type) {
        return new ApiError(type, 0, null);
    }

    public static ApiError http(int status, @Nullable String serverMessage) {
        return new ApiError(Type.HTTP, status, serverMessage);
    }

    public static ApiError invalidResponse(@Nullable String serverMessage) {
        return new ApiError(Type.INVALID_RESPONSE, 0, serverMessage);
    }

    public Type getType() {
        return type;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    @Nullable
    public String getServerMessage() {
        return serverMessage;
    }

    @NonNull
    public String getUserMessage(Context context) {
        if (serverMessage != null && !serverMessage.trim().isEmpty()
                && (type == Type.HTTP || type == Type.INVALID_RESPONSE)) {
            return serverMessage;
        }

        switch (type) {
            case NO_NETWORK:
                return context.getString(R.string.network_error_no_connection);
            case LOCAL_NETWORK_PERMISSION:
                return context.getString(R.string.network_error_local_permission);
            case TIMEOUT:
                return context.getString(R.string.network_error_timeout);
            case SERVER_UNREACHABLE:
                return context.getString(R.string.network_error_server_unreachable);
            case HTTP:
                return context.getString(R.string.network_error_http, httpStatus);
            case INVALID_RESPONSE:
                return context.getString(R.string.network_error_invalid_response);
            case UNKNOWN:
            default:
                return context.getString(R.string.network_error_unknown);
        }
    }
}
