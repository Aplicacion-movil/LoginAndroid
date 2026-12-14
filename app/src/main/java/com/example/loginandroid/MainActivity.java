package com.example.loginandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.loginandroid.network.ApiCallback;
import com.example.loginandroid.network.ApiError;
import com.example.loginandroid.network.FreshMarketRepository;
import com.example.loginandroid.network.dto.ProductosResponse;

import retrofit2.Call;

public class MainActivity extends AppCompatActivity {
    private Call<ProductosResponse> catalogRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        loadCatalogStatus();
    }

    private void loadCatalogStatus() {
        ProgressBar progressBar = findViewById(R.id.catalogProgress);
        TextView description = findViewById(R.id.welcomeDescription);
        FreshMarketRepository repository = new FreshMarketRepository(getApplicationContext());

        catalogRequest = repository.getCatalog(null, null, new ApiCallback<ProductosResponse>() {
            @Override
            public void onLoadingChanged(boolean loading) {
                progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
                if (loading) {
                    description.setText(R.string.catalog_loading);
                }
            }

            @Override
            public void onSuccess(ProductosResponse response) {
                int productCount = response.getProductos().size();
                description.setText(getResources().getQuantityString(
                        R.plurals.catalog_loaded,
                        productCount,
                        productCount
                ));
            }

            @Override
            public void onError(ApiError error) {
                description.setText(error.getUserMessage(MainActivity.this));
            }
        });
    }

    @Override
    protected void onDestroy() {
        if (catalogRequest != null) {
            catalogRequest.cancel();
        }
        super.onDestroy();
    }
}
