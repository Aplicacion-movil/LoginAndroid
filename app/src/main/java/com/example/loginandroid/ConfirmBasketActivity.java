package com.example.loginandroid;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.databinding.ConfirmBasketActivityBinding;
import com.example.loginandroid.model.Producto;
import com.example.loginandroid.model.adapters.ProductAdapter;

import com.example.loginandroid.network.ApiCallback;
import com.example.loginandroid.network.ApiError;
import com.example.loginandroid.network.FreshMarketRepository;
import com.example.loginandroid.network.dto.CrearPedidoRequest;
import com.example.loginandroid.network.dto.CrearPedidoResponse;
import com.example.loginandroid.network.dto.LineaPedidoRequest;

import java.util.ArrayList;
import java.util.List;

public class ConfirmBasketActivity extends AppCompatActivity {
    private ConfirmBasketActivityBinding binding;
    private TextView itemCount;
    private RecyclerView itemList;
    private LocalBasketDDBBHandler lbdbh;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ConfirmBasketActivityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int totalItems = getIntent().getIntExtra("TOTAL_ITEMS", 0);

        itemCount = binding.confirmItemsCount;
        itemList = binding.confirmBasketList;

        itemCount.setText("Total de productos: " + totalItems);

        // Database & RecyclerView initialization
        lbdbh = new LocalBasketDDBBHandler(this);
        List<Producto> products = lbdbh.getItems();

        itemList.setLayoutManager(new LinearLayoutManager(this));
        ProductAdapter adapter = new ProductAdapter(this, products, null, true);
        itemList.setAdapter(adapter);

        // Cancel order button
        binding.btnCancelOrder.setOnClickListener(v -> {
            Toast.makeText(ConfirmBasketActivity.this, "¡Pedido cancelado!", Toast.LENGTH_SHORT).show();

            finish();
        });

        // Confirm order button
        binding.btnConfirmOrder.setOnClickListener(v -> {
            try {
                List<LineaPedidoRequest> lines = new ArrayList<>();

                for (Producto item : products) {
                    lines.add(new LineaPedidoRequest(item.getProductId(), item.getQuantity(), item.getPrice()));
                }

                double subtotal = 0.0;

                for (Producto item : products) {
                    subtotal += item.getPrice() * item.getQuantity();
                }

                double total = Math.round((subtotal * 1.10) * 100.0) / 100.0;


                CrearPedidoRequest request = new CrearPedidoRequest("test", "2002", total, lines);

                FreshMarketRepository repository = new FreshMarketRepository(this);
                repository.createOrder(request, new ApiCallback<CrearPedidoResponse>() {
                    @Override
                    public void onSuccess(CrearPedidoResponse data) {
                        // 1. Clear local SQLite basket since the order was successfully created on the server
                        lbdbh.clearBasket();

                        // 2. Show success toast and finish
                        Toast.makeText(ConfirmBasketActivity.this, "¡Pedido realizado con éxito!", Toast.LENGTH_SHORT).show();

                        finish();
                    }

                    @Override
                    public void onError(ApiError error) {
                        // Show the API error message to the user
                        Toast.makeText(ConfirmBasketActivity.this, error.getUserMessage(ConfirmBasketActivity.this), Toast.LENGTH_LONG).show();
                    }
                });
            }
            catch (Exception e) {
                Toast.makeText(ConfirmBasketActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}