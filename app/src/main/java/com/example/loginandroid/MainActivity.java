package com.example.loginandroid;

import com.example.loginandroid.database.LocalBasketDDBBHandler;
;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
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

        //this.deleteDatabase(LocalCestDDBBHandler.DB_NAME);
        LocalBasketDDBBHandler lbdbh = new LocalBasketDDBBHandler(MainActivity.this);
        lbdbh.addNewItem(0, "test", 10.0f, 1, "img");
        lbdbh.getItems();
    }
}