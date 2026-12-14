package com.example.loginandroid.network;

import com.example.loginandroid.network.dto.CrearPedidoRequest;
import com.example.loginandroid.network.dto.CrearPedidoResponse;
import com.example.loginandroid.network.dto.HistorialPedidosResponse;
import com.example.loginandroid.network.dto.ProductosResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

/** Contratos HTTP publicados por el backend PHP. */
public interface FreshMarketApi {
    @GET("productos.php")
    Call<ProductosResponse> getCatalog(
            @Query("categoria") String category,
            @Query("q") String search
    );

    @POST("crear_pedido.php")
    Call<CrearPedidoResponse> createOrder(@Body CrearPedidoRequest order);

    @GET("historial_pedidos.php")
    Call<HistorialPedidosResponse> getOrderHistory(@Query("cliente") String customer);
}
