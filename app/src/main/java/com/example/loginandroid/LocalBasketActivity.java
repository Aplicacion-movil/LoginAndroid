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
import com.example.loginandroid.databinding.LocalBasketActivityBinding;
import com.example.loginandroid.model.Producto;
import com.example.loginandroid.model.adapters.ProductAdapter;

import java.util.List;

public class LocalBasketActivity extends AppCompatActivity {
    private LocalBasketActivityBinding binding;
    private TextView itemCountText;
    private RecyclerView basketList;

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
            //this.deleteDatabase(LocalBasketDDBBHandler.DB_NAME);
            LocalBasketDDBBHandler lbdbh = new LocalBasketDDBBHandler(LocalBasketActivity.this);
            lbdbh.insertItem(0, "test1", 10.0f, 1, "img");
            lbdbh.insertItem(1, "test2", 11.0f, 7, "img");

            List<Producto> products = lbdbh.getItems();
            basketList.setLayoutManager(new LinearLayoutManager(this));
            ProductAdapter adapter = new ProductAdapter(this, products);

            itemCountText.setText("Total de productos: " + products.size());
            basketList.setAdapter(adapter);
        }
        catch (Exception e) {
            Toast.makeText(LocalBasketActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}