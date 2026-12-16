package com.example.loginandroid;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.ui.fragments.FreshMarketSection;

/** Navegación inferior de FreshMarket. */
public class bottomMenu extends Fragment {
    public static final String REQUEST_BASKET_CHANGED = "freshmarket_basket_changed";

    private ImageButton catalogButton;
    private ImageButton basketButton;
    private ImageButton ordersButton;
    private ImageButton favoritesButton;
    private TextView basketBadge;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        return inflater.inflate(R.layout.fragment_bottom_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        catalogButton = view.findViewById(R.id.goMainActivity);
        basketButton = view.findViewById(R.id.goProductsActivity);
        ordersButton = view.findViewById(R.id.goOrders);
        favoritesButton = view.findViewById(R.id.goFavorites);
        basketBadge = view.findViewById(R.id.basketBadge);

        catalogButton.setOnClickListener(ignored -> navigateTo(FreshMarketSection.CATALOGO));
        basketButton.setOnClickListener(ignored -> navigateTo(FreshMarketSection.CARRITO));
        ordersButton.setOnClickListener(ignored -> navigateTo(FreshMarketSection.PEDIDOS));
        favoritesButton.setOnClickListener(ignored -> navigateTo(FreshMarketSection.FAVORITOS));

        getParentFragmentManager().setFragmentResultListener(
                REQUEST_BASKET_CHANGED,
                getViewLifecycleOwner(),
                (requestKey, result) -> refreshBasketBadge()
        );

        setSelectedSection(resolveCurrentSection());
        refreshBasketBadge();
    }

    @Override
    public void onResume() {
        super.onResume();
        setSelectedSection(resolveCurrentSection());
        refreshBasketBadge();
    }

    public void setSelectedSection(FreshMarketSection section) {
        if (catalogButton == null || basketButton == null || ordersButton == null || favoritesButton == null) {
            return;
        }
        updateSelection(catalogButton, section == FreshMarketSection.CATALOGO);
        updateSelection(basketButton, section == FreshMarketSection.CARRITO);
        updateSelection(ordersButton, section == FreshMarketSection.PEDIDOS);
        updateSelection(favoritesButton, section == FreshMarketSection.FAVORITOS);
    }

    private void navigateTo(FreshMarketSection section) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity)requireActivity()).showSection(section);
            setSelectedSection(section);

            return;
        }

        if (section == FreshMarketSection.CARRITO) {
            return;
        }

        Intent intent = new Intent(requireContext(), MainActivity.class);
        intent.putExtra(MainActivity.EXTRA_SECTION, section.name());
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    private FreshMarketSection resolveCurrentSection() {
        if (getActivity() instanceof MainActivity) {
            return ((MainActivity) requireActivity()).getCurrentSection();
        }
        return FreshMarketSection.CARRITO;
    }

    private static void updateSelection(ImageButton button, boolean selected) {
        button.setEnabled(!selected);
        button.setAlpha(selected ? 0.55f : 1f);
        button.setSelected(selected);
    }

    private void refreshBasketBadge() {
        if (basketBadge == null || basketButton == null || getContext() == null) {
            return;
        }

        int quantity;
        try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(requireContext())) {
            quantity = database.getTotalQuantity();
        }

        basketBadge.setVisibility(quantity > 0 ? View.VISIBLE : View.GONE);
        basketBadge.setText(quantity > 99
                ? getString(R.string.basket_badge_many)
                : String.valueOf(quantity));
        basketButton.setContentDescription(getResources().getQuantityString(
                R.plurals.basket_badge_description,
                quantity,
                quantity
        ));
    }
}
