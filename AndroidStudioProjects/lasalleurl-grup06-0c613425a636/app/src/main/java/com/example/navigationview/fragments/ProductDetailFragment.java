package com.example.navigationview.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.navigationview.R;
import com.example.navigationview.models.Product;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.HashSet;
import java.util.Set;

public class ProductDetailFragment extends Fragment {
    private Product product;
    private ImageView ivProductImage;
    private TextView tvProductName, tvProductRating, tvProductStock;
    private TextView tvProductPrice, tvProductOldPrice, tvProductDiscount;
    private TextView tvProductDescription, tvQuantity;
    private ImageButton btnBack, btnMinus, btnPlus;
    private ImageButton btnAddToCart;
    private int quantity = 1;

    private SharedPreferences sharedPreferences;
    private Set<String> favoritesSet;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.detail_view_chara, container, false);

        initViews(view);
        initSharedPreferences();

        if (getArguments() != null) {
            product = (Product) getArguments().getSerializable("product");
            displayProductData();
            setupQuantitySelector();
            setupAddToCartButton();
        }

        return view;
    }

    private void initSharedPreferences() {
        sharedPreferences = requireContext().getSharedPreferences("SalleMarketPrefs", android.content.Context.MODE_PRIVATE);
        favoritesSet = sharedPreferences.getStringSet("favorites", new HashSet<>());
    }

    private void initViews(View view) {
        ivProductImage = view.findViewById(R.id.ivProductImage);
        tvProductName = view.findViewById(R.id.tvProductName);
        tvProductRating = view.findViewById(R.id.tvProductRating);
        tvProductStock = view.findViewById(R.id.tvProductStock);
        tvProductPrice = view.findViewById(R.id.tvProductPrice);
        tvProductOldPrice = view.findViewById(R.id.tvProductOldPrice);
        tvProductDiscount = view.findViewById(R.id.tvProductDiscount);
        tvProductDescription = view.findViewById(R.id.tvProductDescription);
        tvQuantity = view.findViewById(R.id.tvQuantity);

        btnBack = view.findViewById(R.id.btnBack);
        btnMinus = view.findViewById(R.id.btnMinus);
        btnPlus = view.findViewById(R.id.btnPlus);
        btnAddToCart = view.findViewById(R.id.btnAddToCart);

        btnBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());
    }

    private void displayProductData() {
        if (product == null) return;

        tvProductName.setText(product.getTitle());

        tvProductRating.setText("" + product.getRating());

        tvProductStock.setText(product.getStock() + "");

        tvProductPrice.setText(String.format("%.2f €", product.getPrice()));

        if (product.getDiscountPercentage() > 0) {
            double oldPrice = product.getPrice() / (1 - product.getDiscountPercentage() / 100);
            tvProductOldPrice.setText(String.format("%.2f €", oldPrice));
            tvProductOldPrice.setVisibility(View.VISIBLE);

            tvProductDiscount.setText(String.format("-%.0f%%", product.getDiscountPercentage()));
            tvProductDiscount.setVisibility(View.VISIBLE);
        } else {
            tvProductOldPrice.setVisibility(View.GONE);
            tvProductDiscount.setVisibility(View.GONE);
        }

        tvProductDescription.setText(product.getDescription());

        Glide.with(this).load(product.getFirstImage()).into(ivProductImage);

        updateFavoriteButtonUI(isFavorite());
    }

    private void setupQuantitySelector() {
        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvQuantity.setText(String.valueOf(quantity));
            }
        });

        btnPlus.setOnClickListener(v -> {
            quantity++;
            tvQuantity.setText(String.valueOf(quantity));
        });
    }

    private void setupAddToCartButton() {
        btnAddToCart.setOnClickListener(v -> {
            addToCart();
        });
    }

    private void addToCart() {
        String productId = String.valueOf(product.getId());

        String cartKey = "cart_" + productId;
        int currentQuantity = sharedPreferences.getInt(cartKey, 0);
        int newQuantity = currentQuantity + quantity;

        sharedPreferences.edit()
                .putInt(cartKey, newQuantity)
                .apply();

        Toast.makeText(getContext(),
                product.getTitle() + " añadido al carrito (x" + newQuantity + ")",
                Toast.LENGTH_SHORT).show();

        quantity = 0;
        tvQuantity.setText("0");
    }

    private boolean isFavorite() {
        return favoritesSet.contains(String.valueOf(product.getId()));
    }

    private void updateFavoriteButtonUI(boolean isFavorite) {
        if (isFavorite) {
            btnAddToCart.setColorFilter(ContextCompat.getColor(requireContext(), R.color.red));
        } else {
            btnAddToCart.setColorFilter(ContextCompat.getColor(requireContext(), R.color.white));
        }
    }

    private void toggleFavorite() {
        String productId = String.valueOf(product.getId());

        if (favoritesSet.contains(productId)) {

            favoritesSet.remove(productId);
            sharedPreferences.edit()
                    .putStringSet("favorites", favoritesSet)
                    .apply();
            Toast.makeText(getContext(),
                    product.getTitle() + " eliminado de favoritos",
                    Toast.LENGTH_SHORT).show();
            updateFavoriteButtonUI(false);
        } else {

            favoritesSet.add(productId);
            sharedPreferences.edit()
                    .putStringSet("favorites", favoritesSet)
                    .apply();
            Toast.makeText(getContext(),
                    product.getTitle() + " añadido a favoritos",
                    Toast.LENGTH_SHORT).show();
            updateFavoriteButtonUI(true);
        }
    }
}