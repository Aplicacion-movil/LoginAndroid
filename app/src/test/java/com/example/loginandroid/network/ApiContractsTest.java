package com.example.loginandroid.network;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.loginandroid.network.dto.CrearPedidoRequest;
import com.example.loginandroid.network.dto.HistorialPedidosResponse;
import com.example.loginandroid.network.dto.LineaPedidoRequest;
import com.example.loginandroid.network.dto.ProductosResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import org.junit.Test;

import java.net.SocketTimeoutException;
import java.util.Arrays;

public class ApiContractsTest {
    private final Gson gson = new Gson();

    @Test
    public void parsesCatalogContract() {
        String json = "{\"estado\":\"ok\",\"total\":1,\"productos\":[{"
                + "\"id\":1,\"nombre\":\"Leche\",\"descripcion\":\"Entera\","
                + "\"categoria\":\"Lácteos\",\"precio\":1.15,\"stock\":40,"
                + "\"imagen_url\":\"https://example.com/leche.png\"}]}";

        ProductosResponse response = gson.fromJson(json, ProductosResponse.class);

        assertTrue(response.isValid());
        assertEquals(1, response.getTotal());
        assertEquals("Leche", response.getProductos().get(0).getNombre());
        assertEquals(1.15, response.getProductos().get(0).getPrecio(), 0.001);
    }

    @Test
    public void serializesCreateOrderContract() {
        CrearPedidoRequest request = new CrearPedidoRequest(
                "Laura Martínez",
                "Calle Mayor 14",
                5.71,
                Arrays.asList(
                        new LineaPedidoRequest(1, 2, 1.15),
                        new LineaPedidoRequest(2, 1, 2.89)
                )
        );

        JsonObject json = JsonParser.parseString(gson.toJson(request)).getAsJsonObject();

        assertEquals("Laura Martínez", json.get("cliente_nombre").getAsString());
        assertEquals(5.71, json.get("total").getAsDouble(), 0.001);
        assertEquals(1, json.getAsJsonArray("lineas").get(0).getAsJsonObject()
                .get("producto_id").getAsInt());
        assertEquals(1.15, json.getAsJsonArray("lineas").get(0).getAsJsonObject()
                .get("precio_unitario").getAsDouble(), 0.001);
        assertFalse(json.has("clienteNombre"));
    }

    @Test
    public void parsesOrderHistoryContract() {
        String json = "{\"estado\":\"ok\",\"total\":1,\"pedidos\":[{"
                + "\"id\":2,\"cliente_nombre\":\"Laura Martínez\","
                + "\"direccion\":\"Calle Mayor 14\",\"total\":5.71,"
                + "\"fecha_pedido\":\"2026-11-30 16:37:16\",\"numero_articulos\":3,"
                + "\"lineas\":[{\"id\":2,\"producto_id\":1,"
                + "\"producto_nombre\":\"Leche\",\"cantidad\":3,"
                + "\"precio_unitario\":1.15,\"subtotal\":3.45,"
                + "\"imagen_url\":\"https://example.com/leche.png\"}]}]}";

        HistorialPedidosResponse response = gson.fromJson(json, HistorialPedidosResponse.class);

        assertTrue(response.isValid());
        assertEquals(3, response.getPedidos().get(0).getNumeroArticulos());
        assertEquals("Laura Martínez", response.getPedidos().get(0).getClienteNombre());
    }

    @Test
    public void mapsTimeoutAndInvalidJsonSeparately() {
        assertEquals(
                ApiError.Type.TIMEOUT,
                ApiErrorMapper.fromFailure(new SocketTimeoutException()).getType()
        );
        assertEquals(
                ApiError.Type.INVALID_RESPONSE,
                ApiErrorMapper.fromFailure(new JsonSyntaxException("JSON inválido")).getType()
        );
    }
}
