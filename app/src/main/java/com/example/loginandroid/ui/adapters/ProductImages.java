package com.example.loginandroid.ui.adapters;

import android.widget.ImageView;

import com.example.loginandroid.R;
import com.squareup.picasso.Picasso;

final class ProductImages {
    private ProductImages() {
    }

    static void load(ImageView image, String imageUrl) {
        Picasso.get().cancelRequest(image);
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            image.setImageResource(R.drawable.ic_product_placeholder);
            return;
        }
        Picasso.get()
                .load(imageUrl.trim())
                .placeholder(R.drawable.ic_product_placeholder)
                .error(R.drawable.ic_product_placeholder)
                .fit()
                .centerCrop()
                .into(image);
    }
}
