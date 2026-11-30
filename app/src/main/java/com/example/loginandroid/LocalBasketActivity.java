package com.example.loginandroid;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.databinding.LocalBasketActivityBinding;

import com.example.loginandroid.database.LocalBasketDDBBHandler;

public class LocalBasketActivity extends AppCompatActivity {
    TextView itemCountText = findViewById(R.id.itemsCount);
    RecyclerView basketList = findViewById(R.id.basketItems);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        LocalBasketActivityBinding binding = LocalBasketActivityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //this.deleteDatabase(LocalCestDDBBHandler.DB_NAME);
        LocalBasketDDBBHandler lbdbh = new LocalBasketDDBBHandler(LocalBasketActivity.this);
        lbdbh.insertItem(0, "test", 10.0f, 1, "img");
        lbdbh.getItems();
    }
}