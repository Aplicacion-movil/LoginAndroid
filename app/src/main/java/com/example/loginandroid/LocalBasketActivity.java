package com.example.loginandroid;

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
            adapter = new ProductAdapter(this, products, () -> refreshProducts());
            basketList.setAdapter(adapter);

            binding.addItem.setOnClickListener(v -> addNewProduct());

            refreshProducts();
        }
        catch (Exception e) {
            Toast.makeText(LocalBasketActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void addNewProduct() {
        View dialogView = getLayoutInflater().inflate(R.layout.add_product_activity, null);

        com.google.android.material.textfield.TextInputEditText etName = dialogView.findViewById(R.id.etProductName);
        com.google.android.material.textfield.TextInputEditText etPrice = dialogView.findViewById(R.id.etProductPrice);
        com.google.android.material.textfield.TextInputEditText etQuantity = dialogView.findViewById(R.id.etProductQuantity);
        android.widget.Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        android.widget.Button btnAddProduct = dialogView.findViewById(R.id.btnAddProduct);

        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnAddProduct.setOnClickListener(v -> {
            String name = etName.getText() != null ? etName.getText().toString().trim() : "";
            String priceStr = etPrice.getText() != null ? etPrice.getText().toString().trim() : "";
            String quantStr = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "1";

            if (name.isEmpty()) {
                etName.setError("Introduce un nombre");
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (NumberFormatException e) {
                etPrice.setError("Introduce un precio válido");
                return;
            }

            int quantity = 1;
            try {
                quantity = Integer.parseInt(quantStr);
            } catch (NumberFormatException ignored) {}

            long nextId = lbdbh.getNextProductId();
            lbdbh.addOrAccumulateItem(nextId, name, price, quantity, "img");
            refreshProducts();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void refreshProducts() {
        products.clear();
        products.addAll(lbdbh.getItems());
        adapter.notifyDataSetChanged();

        itemCountText.setText("Total de productos: " + products.size());

        if (products.isEmpty()) {
            basketList.setVisibility(View.GONE);
            binding.emptyStateView.emptyStateLayout.setVisibility(View.VISIBLE);
        } else {
            basketList.setVisibility(View.VISIBLE);
            binding.emptyStateView.emptyStateLayout.setVisibility(View.GONE);
        }
    }
}