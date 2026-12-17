package com.example.loginandroid;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.network.LocalNetworkAccess;
import com.example.loginandroid.ui.fragments.CarritoFragment;
import com.example.loginandroid.ui.fragments.CatalogoFragment;
import com.example.loginandroid.ui.fragments.FavoritosFragment;
import com.example.loginandroid.ui.fragments.FreshMarketSection;
import com.example.loginandroid.ui.fragments.PedidosFragment;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
    public static final String EXTRA_SECTION = "com.example.loginandroid.SECTION";
    public static final String REQUEST_BASKET_CHANGED = "freshmarket_basket_changed";
    public static final String REQUEST_NETWORK_GRANTED = "freshmarket_network_granted";

    private final ActivityResultLauncher<String> localNetworkPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    getSupportFragmentManager().setFragmentResult(REQUEST_NETWORK_GRANTED, Bundle.EMPTY);
                }
            });
    private BottomNavigationView navigation;
    private FreshMarketSection pendingSection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return new WindowInsetsCompat.Builder(insets)
                    .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.NONE)
                    .build();
        });

        navigation = findViewById(R.id.bottomNavigation);
        navigation.setOnItemSelectedListener(item -> showSection(sectionForItem(item.getItemId())));
        getSupportFragmentManager().setFragmentResultListener(
                REQUEST_BASKET_CHANGED, this, (key, result) -> refreshBasketBadge());

        Fragment restored = getSupportFragmentManager().findFragmentById(R.id.mainContentContainer);
        if (restored == null) {
            showSection(sectionFromName(getIntent().getStringExtra(EXTRA_SECTION)));
            requestLocalNetworkAccess();
        } else {
            navigation.getMenu().findItem(itemForSection(sectionFromName(restored.getTag()))).setChecked(true);
        }
    }

    public boolean requestLocalNetworkAccess() {
        if (!LocalNetworkAccess.isPermissionRequired(this)) {
            return false;
        }
        localNetworkPermission.launch(LocalNetworkAccess.PERMISSION);
        return true;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        FreshMarketSection section = sectionFromName(intent.getStringExtra(EXTRA_SECTION));
        if (!showSection(section)) {
            pendingSection = section;
        }
    }

    @Override
    protected void onResumeFragments() {
        super.onResumeFragments();
        if (pendingSection != null && showSection(pendingSection)) {
            pendingSection = null;
        }
        refreshBasketBadge();
    }

    public boolean showSection(FreshMarketSection section) {
        if (getSupportFragmentManager().isStateSaved()) {
            return false;
        }
        Fragment current = getSupportFragmentManager().findFragmentById(R.id.mainContentContainer);
        if (current == null || !section.name().equals(current.getTag())) {
            Fragment destination;
            switch (section) {
                case CARRITO:
                    destination = new CarritoFragment();
                    break;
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
            getSupportFragmentManager().beginTransaction()
                    .setReorderingAllowed(true)
                    .replace(R.id.mainContentContainer, destination, section.name())
                    .commitNow();
        }
        navigation.getMenu().findItem(itemForSection(section)).setChecked(true);
        return true;
    }

    private void refreshBasketBadge() {
        int quantity;
        try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(this)) {
            quantity = database.getTotalQuantity();
        } catch (RuntimeException error) {
            navigation.removeBadge(R.id.nav_basket);
            return;
        }
        if (quantity == 0) {
            navigation.removeBadge(R.id.nav_basket);
            return;
        }
        BadgeDrawable badge = navigation.getOrCreateBadge(R.id.nav_basket);
        badge.setMaxNumber(99);
        badge.setNumber(quantity);
        badge.setContentDescriptionQuantityStringsResource(R.plurals.basket_badge_description);
    }

    private static FreshMarketSection sectionFromName(String name) {
        for (FreshMarketSection section : FreshMarketSection.values()) {
            if (section.name().equals(name)) {
                return section;
            }
        }
        return FreshMarketSection.CATALOGO;
    }

    private static FreshMarketSection sectionForItem(int item) {
        if (item == R.id.nav_basket) {
            return FreshMarketSection.CARRITO;
        }
        if (item == R.id.nav_orders) {
            return FreshMarketSection.PEDIDOS;
        }
        if (item == R.id.nav_favorites) {
            return FreshMarketSection.FAVORITOS;
        }
        return FreshMarketSection.CATALOGO;
    }

    private static int itemForSection(FreshMarketSection section) {
        switch (section) {
            case CARRITO:
                return R.id.nav_basket;
            case PEDIDOS:
                return R.id.nav_orders;
            case FAVORITOS:
                return R.id.nav_favorites;
            default:
                return R.id.nav_catalog;
        }
    }
}
