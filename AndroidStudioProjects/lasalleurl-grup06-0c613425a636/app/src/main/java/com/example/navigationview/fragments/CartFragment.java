package com.example.navigationview.fragments;

import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.navigationview.R;
import com.example.navigationview.adapters.CartAdapter;
import com.example.navigationview.models.CartItem;
import com.example.navigationview.models.Product;
import com.example.navigationview.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartFragment extends Fragment {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private TextView tvTotalPrice, tvEmptyCart;
    private Button btnCheckout;
    private SharedPreferences sharedPreferences;
    private List<CartItem> cartItems = new ArrayList<>();
    private double totalPrice = 0.0;
    private int userId;

    public CartFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        initViews(view);
        initSharedPreferences();
        loadCart();

        btnCheckout.setOnClickListener(v -> showCheckoutDialog());

        return view;
    }

    private void initViews(View view){

        recyclerView = view.findViewById(R.id.recyclerViewCart);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        tvTotalPrice = view.findViewById(R.id.tvTotalPrice);
        tvEmptyCart = view.findViewById(R.id.tvEmptyCart);
        btnCheckout = view.findViewById(R.id.btnCheckout);
    }

    private void initSharedPreferences(){

        sharedPreferences = requireContext().getSharedPreferences("SalleMarketPrefs", Context.MODE_PRIVATE);
        userId = sharedPreferences.getInt("userId",-1);

    }

    private void loadCart(){

        cartItems.clear();

        if(userId==-1){
            showEmptyState(true);
            return;
        }

        String prefix = "cart_" + userId + "_";

        for(String key : sharedPreferences.getAll().keySet()){

            if(key.startsWith(prefix)){

                int productId = Integer.parseInt(key.replace(prefix,""));
                int quantity = sharedPreferences.getInt(key,0);

                if(quantity>0){
                    cartItems.add(new CartItem(productId,quantity));
                }
            }
        }

        if(cartItems.isEmpty()){
            showEmptyState(true);
        }else{
            loadProducts();
        }
    }

    private void loadProducts(){
        for(CartItem item : cartItems){

            RetrofitClient.getInstance()
                    .getApiService()
                    .getProductById(item.getProductId())
                    .enqueue(new Callback<Product>() {

                        @Override
                        public void onResponse(Call<Product> call, Response<Product> response) {

                            if(response.isSuccessful() && response.body()!=null){

                                item.setProduct(response.body());

                                adapter.notifyDataSetChanged();
                                updateTotal();
                            }
                        }

                        @Override
                        public void onFailure(Call<Product> call, Throwable t) {

                        }
                    });
        }

        setupAdapter();
    }

    private void setupAdapter(){
        adapter = new CartAdapter(cartItems,new CartAdapter.CartListener() {

            @Override
            public void onQuantityChanged(CartItem item) {

                updateTotal();
                saveCart();
            }
            @Override
            public void onItemRemoved(CartItem item) {

                cartItems.remove(item);

                adapter.notifyDataSetChanged();

                updateTotal();
                saveCart();
                showEmptyState(cartItems.isEmpty());
            }
        });

        recyclerView.setAdapter(adapter);
    }

    private void showEmptyState(boolean isEmpty) {
        if (isEmpty) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            btnCheckout.setEnabled(false);
        } else {
            tvEmptyCart.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            btnCheckout.setEnabled(true);
        }
    }

    private void updateTotal() {
        totalPrice = 0.0;
        for (CartItem item : cartItems) {
            if (item.getProduct() != null) {
                totalPrice += item.getSubtotal();
            }
        }
        tvTotalPrice.setText(String.format("%.2f €", totalPrice));
    }

    private void saveCart() {
        if (userId == -1) return;

        SharedPreferences.Editor editor = sharedPreferences.edit();
        String prefix = "cart_" + userId + "_";

        for (String key : sharedPreferences.getAll().keySet()) {
            if (key.startsWith(prefix)) {
                editor.remove(key);
            }
        }

        for (CartItem item : cartItems) {
            if (item.getProduct() != null && item.getQuantity() > 0) {
                String key = prefix + item.getProduct().getId();
                editor.putInt(key, item.getQuantity());
            }
        }
        editor.apply();
    }

    private void showCheckoutDialog() {
        if (cartItems.isEmpty()) {
            Toast.makeText(getContext(), "El carrito está vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        String balanceKey = "balance_" + userId;
        float balance = sharedPreferences.getFloat(balanceKey, 1000);

        if (totalPrice > balance) {
            new AlertDialog.Builder(getContext())
                    .setTitle("Saldo insuficiente")
                    .setMessage("No tienes saldo suficiente.\n\n" +
                            "Total: " + String.format("%.2f €", totalPrice) + "\n" +
                            "Saldo: " + balance + " €")
                    .setPositiveButton("Aceptar", null)
                    .show();
            return;
        }

        new AlertDialog.Builder(getContext())
                .setTitle("Confirmar compra")
                .setMessage("¿Confirmas la compra?\n\nTotal: " + String.format("%.2f €", totalPrice))
                .setPositiveButton("Comprar", (dialog, which) -> showPaymentMethodDialog())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showPaymentMethodDialog() {
        new AlertDialog.Builder(getContext())
                .setTitle("Método de pago")
                .setMessage("Elige cómo quieres pagar\nTotal: " + String.format("%.2f €", totalPrice))
                .setPositiveButton("Visa", (d, which) -> processCheckout())
                .setNegativeButton("Bizum", (d, which) -> processCheckout())
                .setCancelable(true)
                .show();
    }

    private void processCheckout() {
        String balanceKey = "balance_" + userId;
        float balance = sharedPreferences.getFloat(balanceKey, 1000f);
        float newBalance = (float) (balance - totalPrice);

        SharedPreferences.Editor editor = sharedPreferences.edit();

        editor.putFloat(balanceKey, newBalance);

        String prefix = "cart_" + userId + "_";
        for (String key : sharedPreferences.getAll().keySet()) {
            if (key.startsWith(prefix)) {
                editor.remove(key);
            }
        }
        editor.apply();
        cartItems.clear();

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        showEmptyState(true);
        updateTotal();
        Toast.makeText(getContext(),
                "Compra realizada!\nSaldo: " + newBalance + " €",
                Toast.LENGTH_LONG).show();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }
}