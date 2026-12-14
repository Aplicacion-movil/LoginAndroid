package com.example.loginandroid;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.databinding.LocalBasketActivityBinding;
import com.example.loginandroid.model.Producto;
import com.example.loginandroid.model.adapters.ProductAdapter;

import java.util.List;

public class LocalBasketActivity extends AppCompatActivity {
    private LocalBasketActivityBinding binding;
    private LocalBasketDDBBHandler database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = LocalBasketActivityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        database = new LocalBasketDDBBHandler(getApplicationContext());
        binding.basketItems.setLayoutManager(new LinearLayoutManager(this));

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBasket();
    }

    private void loadBasket() {
        try {
            List<Producto> products = database.getItems();
            binding.basketItems.setAdapter(new ProductAdapter(
                    this,
                    products,
                    this::onBasketChanged
            ));
            refreshBasketSummary();
        } catch (RuntimeException error) {
            Toast.makeText(this, R.string.basket_load_error, Toast.LENGTH_LONG).show();
        }
    }

    private void onBasketChanged() {
        refreshBasketSummary();
        getSupportFragmentManager().setFragmentResult(
                bottomMenu.REQUEST_BASKET_CHANGED,
                Bundle.EMPTY
        );
    }

    private void refreshBasketSummary() {
        int totalQuantity = database.getTotalQuantity();
        binding.itemsCount.setText(getResources().getQuantityString(
                R.plurals.basket_items_count,
                totalQuantity,
                totalQuantity
        ));
        binding.emptyBasketMessage.setVisibility(
                totalQuantity == 0 ? View.VISIBLE : View.GONE
        );
    }

    @Override
    protected void onDestroy() {
        if (database != null) {
            database.close();
        }
        binding = null;
        super.onDestroy();
    }
}
