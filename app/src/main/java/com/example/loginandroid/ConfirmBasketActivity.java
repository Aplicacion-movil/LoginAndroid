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
        binding.btnCancelOrder.setOnClickListener(v -> finish());

        // Confirm order button
        binding.btnConfirmOrder.setOnClickListener(v -> {
            Toast.makeText(ConfirmBasketActivity.this, "¡Pedido confirmado correctamente!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}