package com.example.loginandroid;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.loginandroid.ui.fragments.CatalogoFragment;
import com.example.loginandroid.ui.fragments.FavoritosFragment;
import com.example.loginandroid.ui.fragments.FreshMarketSection;
import com.example.loginandroid.ui.fragments.PedidosFragment;

public class MainActivity extends AppCompatActivity {
    public static final String EXTRA_SECTION = "com.example.loginandroid.SECTION";

    private FreshMarketSection currentSection = FreshMarketSection.CATALOGO;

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

        if (savedInstanceState == null) {
            showSection(sectionFromName(getIntent().getStringExtra(EXTRA_SECTION)));
        } else {
            Fragment currentFragment = getSupportFragmentManager()
                    .findFragmentById(R.id.mainContentContainer);
            currentSection = sectionFromName(currentFragment == null ? null : currentFragment.getTag());
            updateBottomMenu();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showSection(sectionFromName(intent.getStringExtra(EXTRA_SECTION)));
    }

    public void showSection(FreshMarketSection section) {
        if (section == FreshMarketSection.CARRITO) {
            startActivity(new Intent(this, LocalBasketActivity.class));
            return;
        }

        Fragment currentFragment = getSupportFragmentManager()
                .findFragmentById(R.id.mainContentContainer);
        if (currentFragment != null && section.name().equals(currentFragment.getTag())) {
            currentSection = section;
            updateBottomMenu();
            return;
        }

        Fragment destination;
        switch (section) {
            case FAVORITOS:
                destination = new FavoritosFragment();
                break;
            case PEDIDOS:
                destination = new PedidosFragment();
                break;
            default:
                destination = new CatalogoFragment();
                break;
        }
        getSupportFragmentManager()
                .beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.mainContentContainer, destination, section.name())
                .commit();
        currentSection = section;
        updateBottomMenu();
    }

    public FreshMarketSection getCurrentSection() {
        return currentSection;
    }

    private static FreshMarketSection sectionFromName(String name) {
        if (FreshMarketSection.FAVORITOS.name().equals(name)) {
            return FreshMarketSection.FAVORITOS;
        }
        if (FreshMarketSection.PEDIDOS.name().equals(name)) {
            return FreshMarketSection.PEDIDOS;
        }
        return FreshMarketSection.CATALOGO;
    }

    private void updateBottomMenu() {
        Fragment fragment = getSupportFragmentManager()
                .findFragmentById(R.id.bottomMenuContainer);
        if (fragment instanceof bottomMenu) {
            ((bottomMenu) fragment).setSelectedSection(currentSection);
        }
    }
}
