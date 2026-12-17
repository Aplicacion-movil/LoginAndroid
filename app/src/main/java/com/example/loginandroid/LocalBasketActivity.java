package com.example.loginandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.example.loginandroid.databinding.LocalBasketActivityBinding;
import com.example.loginandroid.model.Producto;
import com.example.loginandroid.model.adapters.ProductAdapter;

import java.util.List;

public class LocalBasketActivity extends AppCompatActivity {
    private LocalBasketActivityBinding binding;
    private TextView itemCountText;
    private RecyclerView basketList;
    private LocalBasketDDBBHandler lbdbh;
    private List<Producto> products;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = LocalBasketActivityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize view variables inside onCreate
        itemCountText = binding.itemsCount;
        basketList = binding.basketItems;

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            return insets;
        });

        try {
            lbdbh = new LocalBasketDDBBHandler(LocalBasketActivity.this);
            products = lbdbh.getItems();

            basketList.setLayoutManager(new LinearLayoutManager(this));
            adapter = new ProductAdapter(this, products, () -> refreshProducts(), false);
            basketList.setAdapter(adapter);

            binding.confirmButton.setOnClickListener(v -> confirmBasket());

            refreshProducts();
        }
        catch (Exception e) {
            Toast.makeText(LocalBasketActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (lbdbh != null) {
            refreshProducts();
        }
    }

    private void confirmBasket() {
        if (!lbdbh.getItems().isEmpty()) {
            Intent intent = new Intent(LocalBasketActivity.this, ConfirmBasketActivity.class);
            intent.putExtra("TOTAL_ITEMS", products.size());

            startActivity(intent);
        }
        else {
            Toast.makeText(LocalBasketActivity.this, "Error: Basket is empty", Toast.LENGTH_LONG).show();
        }
    }

    private void refreshProducts() {
        products.clear();
        products.addAll(lbdbh.getItems());
        adapter.notifyDataSetChanged();

        itemCountText.setText("Total de productos: " + products.size());

        if (products.isEmpty()) {
            basketList.setVisibility(View.GONE);
            binding.emptyStateView.getRoot().setVisibility(View.VISIBLE);
        } else {
            basketList.setVisibility(View.VISIBLE);
            binding.emptyStateView.getRoot().setVisibility(View.GONE);
        }
    }
}