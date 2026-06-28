package com.example.navigationview.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.navigationview.R;
import com.example.navigationview.adapters.ImageProductAdapter;
import com.example.navigationview.models.Product;

public class ProductDetailFragment extends Fragment {
    private RecyclerView rvProductImages;
    private Product product;
    private ImageView ivProductImage;
    private TextView tvProductName, tvProductRating, tvProductStock;
    private TextView tvProductPrice, tvProductOldPrice, tvProductDiscount, tvProductCategory;
    private TextView tvProductDescription, tvQuantity;
    private ImageButton btnBack, btnMinus, btnPlus, btnFavorite;
    private Button btnAddToCart;
    private int quantity = 1;

    private SharedPreferences sharedPreferences;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.detail_view_prod, container, false);

        initViews(view);
        initSharedPreferences();

        if (getArguments() != null) {
            product = (Product) getArguments().getSerializable("product");
            displayProductData();
            setupQuantitySelector();
            setupAddToCartButton();
            isFavorite();
            setupFavoriteButton();
        }

        return view;
    }

    private void initSharedPreferences() {
        sharedPreferences = requireContext().getSharedPreferences("SalleMarketPrefs", Context.MODE_PRIVATE);
    }

    private void initViews(View view) {
        ivProductImage = view.findViewById(R.id.ivProductImage);
        tvProductName = view.findViewById(R.id.tvProductName);
        tvProductCategory = view.findViewById(R.id.tvProductCategory);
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
        btnFavorite = view.findViewById(R.id.btnFavorite);

        rvProductImages = view.findViewById(R.id.rvProductImages);

        rvProductImages.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );

        btnBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());


    }

    private void displayProductData() {
        if (product == null){
            return;
        }
        ImageProductAdapter imagesAdapter =
                new ImageProductAdapter(product.getImages(), image -> {

                    Glide.with(this)
                            .load(image)
                            .into(ivProductImage);
                });

        rvProductImages.setAdapter(imagesAdapter);

        tvProductCategory.setText(product.getCategory());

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
        int userId = sharedPreferences.getInt("userId", -1);

        String cartKey = "cart_" + userId + "_" + product.getId();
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


    private void setupFavoriteButton(){
        btnFavorite.setOnClickListener(v -> {
            toggleFavorite();
        });
    }
    private void updateFavoriteButtonUI(boolean isFavorite) {
        if (isFavorite) {
            btnFavorite.setColorFilter(ContextCompat.getColor(requireContext(), R.color.red));
        } else {
            btnFavorite.setColorFilter(ContextCompat.getColor(requireContext(), R.color.light_gray));
        }
    }

    private void saveToFavorites() {

        int userId = sharedPreferences.getInt("userId", -1);

        sharedPreferences.edit()
                .putBoolean("favorite_" + userId + "_" + product.getId(), true)
                .apply();

        updateFavoriteButtonUI(true);

        Toast.makeText(getContext(),
                product.getTitle() + " añadido a favoritos",
                Toast.LENGTH_SHORT).show();
    }

    private void removeFromFavorites() {

        int userId = sharedPreferences.getInt("userId", -1);

        sharedPreferences.edit()
                .remove("favorite_" + userId + "_" + product.getId())
                .apply();

        updateFavoriteButtonUI(false);

        Toast.makeText(getContext(),
                product.getTitle() + " eliminado de favoritos",
                Toast.LENGTH_SHORT).show();
    }

    private boolean isFavorite() {

        int userId = sharedPreferences.getInt("userId", -1);

        return sharedPreferences.getBoolean(
                "favorite_" + userId + "_" + product.getId(),
                false
        );
    }

    private void toggleFavorite() {
        if (isFavorite()) {
            removeFromFavorites();
        } else {
            saveToFavorites();
        }
    }
}