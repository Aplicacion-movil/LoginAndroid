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

public class bottomMenu extends Fragment {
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
        ImageButton productsButton = view.findViewById(R.id.goProductsActivity);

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

            mainButton.setOnClickListener(v -> {
                Intent intent = new Intent(requireContext(), MainActivity.class);
                startActivity(intent);
            });
        }
    }
}