package com.example.loginandroid.network;

import com.example.loginandroid.network.dto.ErrorResponse;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.EOFException;
import java.io.IOException;
import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;

import okhttp3.ResponseBody;
import retrofit2.Response;

/** Convierte fallos de Retrofit, transporte y JSON a errores comprensibles. */
final class ApiErrorMapper {
    private ApiErrorMapper() {
    }

    static ApiError fromHttp(Response<?> response, Gson gson) {
        String message = null;
        ResponseBody errorBody = response.errorBody();

        if (errorBody != null) {
            try (ResponseBody body = errorBody) {
                ErrorResponse parsed = gson.fromJson(body.string(), ErrorResponse.class);
                if (parsed != null) {
                    message = parsed.getMensaje();
                }
            } catch (IOException | JsonParseException ignored) {
                // El código HTTP sigue siendo útil aunque el cuerpo de error no sea JSON válido.
            }
        }

        return ApiError.http(response.code(), message);
    }

    static ApiError fromFailure(Throwable error) {
        if (error instanceof SocketTimeoutException) {
            return ApiError.of(ApiError.Type.TIMEOUT);
        }
        if (error instanceof UnknownHostException
                || error instanceof ConnectException
                || error instanceof NoRouteToHostException) {
            return ApiError.of(ApiError.Type.SERVER_UNREACHABLE);
        }
        if (error instanceof JsonParseException || error instanceof EOFException) {
            return ApiError.invalidResponse(null);
        }
        if (error instanceof IOException) {
            return ApiError.of(ApiError.Type.SERVER_UNREACHABLE);
        }
        return ApiError.of(ApiError.Type.UNKNOWN);
    }
}
