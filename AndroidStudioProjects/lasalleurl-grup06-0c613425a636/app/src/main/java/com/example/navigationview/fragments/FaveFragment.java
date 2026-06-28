package com.example.navigationview.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import com.example.navigationview.R;
import com.example.navigationview.adapters.ProductAdapter;
import com.example.navigationview.models.Product;
import com.example.navigationview.network.RetrofitClient;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;


import java.util.ArrayList;
import java.util.List;

import retrofit2.Callback;

import retrofit2.Call;
import retrofit2.Response;

public class FaveFragment extends Fragment {

    private RecyclerView recyclerView;
    private ProductAdapter adapter;
    private SharedPreferences sharedPreferences;
    private List<Product> favorites = new ArrayList<>();


    public FaveFragment() {
        // Required empty public constructor
    }

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_fave, container, false);

        initViews(view);
        initSharedPreferences();
        loadFavorites();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewProducts);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        adapter = new ProductAdapter(favorites, product -> {

            ProductDetailFragment detailFragment = new ProductDetailFragment();

            Bundle bundle = new Bundle();
            bundle.putSerializable("product", product);
            detailFragment.setArguments(bundle);

            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, detailFragment)
                    .addToBackStack(null)
                    .commit();
        });
        recyclerView.setAdapter(adapter);
    }

    private void initSharedPreferences() {
        sharedPreferences = requireContext().getSharedPreferences("SalleMarketPrefs", android.content.Context.MODE_PRIVATE);
    }

    private void loadFavorites() {

        favorites.clear();

        for (String key : sharedPreferences.getAll().keySet()) {

            if (key.startsWith("favorite_")
                    && sharedPreferences.getBoolean(key, false)) {

                int productId = Integer.parseInt(key.replace("favorite_", ""));

                RetrofitClient.getInstance()
                        .getApiService()
                        .getProductById(productId)
                        .enqueue(new Callback<Product>() {

                            @Override
                            public void onResponse(Call<Product> call, Response<Product> response) {

                                if (response.isSuccessful() && response.body() != null) {

                                    favorites.add(response.body());
                                    adapter.notifyDataSetChanged();
                                }
                            }

                            @Override
                            public void onFailure(Call<Product> call, Throwable t) {

                            }
                        });
            }
        }
    }
}
