package com.example.loginandroid;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.loginandroid.database.LocalBasketDDBBHandler;

public class bottomMenu extends Fragment {
    public static final String REQUEST_BASKET_CHANGED = "freshmarket_basket_changed";

    private ImageButton productsButton;
    private TextView basketBadge;

    public bottomMenu() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_bottom_menu, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageButton mainButton = view.findViewById(R.id.goMainActivity);
        productsButton = view.findViewById(R.id.goProductsActivity);
        basketBadge = view.findViewById(R.id.basketBadge);

        mainButton.setVisibility(View.VISIBLE);
        productsButton.setVisibility(View.VISIBLE);

        if (getActivity() instanceof MainActivity) {
            mainButton.setVisibility(View.GONE);

            productsButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), LocalBasketActivity.class);
                startActivity(intent);
            });
        }
        else if (getActivity() instanceof LocalBasketActivity) {
            productsButton.setVisibility(View.GONE);
            basketBadge.setVisibility(View.GONE);

            mainButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), MainActivity.class);
                startActivity(intent);
            });
        }

        getParentFragmentManager().setFragmentResultListener(
                REQUEST_BASKET_CHANGED,
                getViewLifecycleOwner(),
                (requestKey, result) -> refreshBasketBadge()
        );
        refreshBasketBadge();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshBasketBadge();
    }

    private void refreshBasketBadge() {
        if (basketBadge == null || productsButton == null || getContext() == null
                || getActivity() instanceof LocalBasketActivity) {
            return;
        }

        int quantity;
        try (LocalBasketDDBBHandler database = new LocalBasketDDBBHandler(requireContext())) {
            quantity = database.getTotalQuantity();
        }

        basketBadge.setVisibility(quantity > 0 ? View.VISIBLE : View.GONE);
        basketBadge.setText(quantity > 99 ? getString(R.string.basket_badge_many) : String.valueOf(quantity));
        productsButton.setContentDescription(getResources().getQuantityString(
                R.plurals.basket_badge_description,
                quantity,
                quantity
        ));
    }
}
