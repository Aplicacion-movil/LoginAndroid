package com.example.loginandroid.model.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.loginandroid.R;
import com.example.loginandroid.database.LocalBasketDDBBHandler;
import com.example.loginandroid.model.Producto;
import com.squareup.picasso.Picasso;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/** Adaptador de los productos guardados en la cesta SQLite. */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductoViewHolder> {
    public interface OnBasketChangedListener {
        void onBasketChanged();
    }

    private final List<Producto> products;
    private final LocalBasketDDBBHandler database;
    private final OnBasketChangedListener listener;
    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-ES"));

    public ProductAdapter(
            Context context,
            List<Producto> products,
            OnBasketChangedListener listener
    ) {
        this.products = products;
        this.database = new LocalBasketDDBBHandler(context.getApplicationContext());
        this.listener = listener;
    }

    @NonNull
    @Override
    public ProductoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.recyclerview_row, parent, false);
        return new ProductoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductoViewHolder holder, int position) {
        Producto product = products.get(position);
        holder.name.setText(product.getName());
        holder.price.setText(currencyFormat.format(product.getPrice()));
        holder.quantity.setText(String.valueOf(product.getQuantity()));
        holder.image.setContentDescription(holder.itemView.getContext().getString(
                R.string.basket_product_image,
                product.getName()
        ));

        Picasso.get().cancelRequest(holder.image);
        if (product.getImage() == null || product.getImage().trim().isEmpty()) {
            holder.image.setImageResource(R.drawable.ic_product_placeholder);
        } else {
            Picasso.get()
                    .load(product.getImage())
                    .placeholder(R.drawable.ic_product_placeholder)
                    .error(R.drawable.ic_product_placeholder)
                    .fit()
                    .centerCrop()
                    .into(holder.image);
        }

        holder.plusButton.setOnClickListener(view -> increaseQuantity(holder));
        holder.minusButton.setOnClickListener(view -> decreaseQuantity(holder));
        holder.deleteButton.setOnClickListener(view -> deleteProduct(holder));
    }

    private void increaseQuantity(ProductoViewHolder holder) {
        int position = holder.getBindingAdapterPosition();
        if (position == RecyclerView.NO_POSITION) {
            return;
        }

        Producto product = products.get(position);
        int newQuantity = product.getQuantity() + 1;
        database.updateProduct(
                (int) product.getId(),
                product.getName(),
                (float) product.getPrice(),
                newQuantity,
                product.getImage()
        );
        products.set(position, copyWithQuantity(product, newQuantity));
        notifyItemChanged(position);
        listener.onBasketChanged();
    }

    private void decreaseQuantity(ProductoViewHolder holder) {
        int position = holder.getBindingAdapterPosition();
        if (position == RecyclerView.NO_POSITION) {
            return;
        }

        Producto product = products.get(position);
        if (product.getQuantity() <= 1) {
            return;
        }

        int newQuantity = product.getQuantity() - 1;
        database.updateProduct(
                (int) product.getId(),
                product.getName(),
                (float) product.getPrice(),
                newQuantity,
                product.getImage()
        );
        products.set(position, copyWithQuantity(product, newQuantity));
        notifyItemChanged(position);
        listener.onBasketChanged();
    }

    private void deleteProduct(ProductoViewHolder holder) {
        int position = holder.getBindingAdapterPosition();
        if (position == RecyclerView.NO_POSITION) {
            return;
        }

        Producto product = products.get(position);
        database.deleteProduct((int) product.getId());
        products.remove(position);
        notifyItemRemoved(position);
        listener.onBasketChanged();
    }

    private static Producto copyWithQuantity(Producto product, int quantity) {
        return new Producto(
                product.getId(),
                product.getProductId(),
                product.getName(),
                product.getPrice(),
                quantity,
                product.getImage()
        );
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    @Override
    public void onDetachedFromRecyclerView(@NonNull RecyclerView recyclerView) {
        database.close();
        super.onDetachedFromRecyclerView(recyclerView);
    }

    public static class ProductoViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView price;
        final TextView quantity;
        final ImageView image;
        final ImageButton plusButton;
        final ImageButton minusButton;
        final ImageButton deleteButton;

        public ProductoViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.txtNombre);
            price = itemView.findViewById(R.id.txtPrecio);
            quantity = itemView.findViewById(R.id.txtCantidad);
            image = itemView.findViewById(R.id.imgProducto);
            plusButton = itemView.findViewById(R.id.btnPlus);
            minusButton = itemView.findViewById(R.id.btnMinus);
            deleteButton = itemView.findViewById(R.id.btnDelete);
        }
    }
}
