package com.example.loginandroid.ui.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.example.loginandroid.MainActivity;
import com.example.loginandroid.R;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.google.android.material.snackbar.Snackbar;

final class BasketActions {
    private BasketActions() {
    }

    static boolean addProduct(
            Fragment fragment, LocalBasketDDBBHandler database, long id, String name,
            double price, int quantity, String imageUrl
    ) {
        try {
            database.addOrAccumulateItem(id, name, price, quantity, imageUrl);
        } catch (RuntimeException error) {
            Snackbar.make(fragment.requireView(), R.string.catalog_add_error, Snackbar.LENGTH_LONG).show();
            return false;
        }

        Snackbar.make(
                        fragment.requireView(),
                        fragment.getString(R.string.catalog_added_to_basket, quantity, name),
                        Snackbar.LENGTH_LONG
                )
                .setAnchorView(R.id.bottomNavigation)
                .setAction(R.string.catalog_view_basket, ignored -> {
                    if (fragment.getActivity() instanceof MainActivity) {
                        ((MainActivity) fragment.getActivity()).showSection(FreshMarketSection.CARRITO);
                    }
                })
                .show();
        fragment.getParentFragmentManager().setFragmentResult(MainActivity.REQUEST_BASKET_CHANGED, Bundle.EMPTY);
        return true;
    }
}
