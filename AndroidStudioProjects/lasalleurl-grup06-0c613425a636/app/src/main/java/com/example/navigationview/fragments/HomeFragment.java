package com.example.navigationview.fragments;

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

import com.example.navigationview.adapters.CategoryAdapter;
import com.example.navigationview.models.Category;
import com.example.navigationview.models.Product;
import com.example.navigationview.models.ProductResponse;
import com.example.navigationview.R;
import com.example.navigationview.network.RetrofitClient;
import com.example.navigationview.adapters.ProductAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Callback;
import retrofit2.Call;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private int totalProducts = 0;
    private final int LIMIT = 20;
    private String nextPageUrl = null;
    private boolean isLoading = false;

    private EditText search;
    private ProductAdapter adapter;
    private CategoryAdapter categoryAdapter;
    private RecyclerView recyclerView;
    private RecyclerView rvCategories;
    private List<Product> allProducts = new ArrayList<>();
    private String currentCategory = "All";


    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewProducts);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));

        rvCategories  = view.findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));


        search = view.findViewById(R.id.etSearch);
        search.setOnEditorActionListener((v, actionId, event) -> {
            String query = search.getText().toString().trim();
            searchProduct(query);
            return true;
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (!isLoading && !recyclerView.canScrollVertically(1)) {
                    if (nextPageUrl != null) {
                        loadMoreProducts(nextPageUrl);
                    }
                }
            }
        });

        loadProducts();
        loadCategories();
        return view;
    }

    private void loadCategories() {
        Call<List<Category>> call = RetrofitClient
                .getInstance()
                .getApiService()
                .getCategories();
        call.enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Category> categories = response.body();
                    Category categoryAll = new Category("All", "All");

                    categories.add(0, categoryAll);

                    categoryAdapter = new CategoryAdapter(categories, category -> {
                        currentCategory = category.getName();
                        filterProductsByCategory(category.getName());
                    });
                    rvCategories.setAdapter(categoryAdapter);

                    Log.d("CATEGORIES", "Categorías cargadas: " + categories.size());
                } else {
                    Log.d("CATEGORIES", "Error al cargar categorías");
                }
            }
            @Override
            public void onFailure(Call<List<Category>> call, Throwable t) {
                Log.d("CATEGORIES", "onFailure: " + t.getMessage());
            }
        });
    }

    private void filterProductsByCategory(String category) {
        if (category.equals("All")) {
            if (adapter != null) {
                adapter.setProducts(allProducts);
            }
        } else {
            Call<ProductResponse> call = RetrofitClient
                    .getInstance()
                    .getApiService()
                    .getProductsByCategory(category);
            call.enqueue(new Callback<ProductResponse>() {
                @Override
                public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Product> filtered = response.body().getProducts();
                        if (adapter != null) {
                            adapter.setProducts(filtered);
                        }
                        Log.d("CATEGORIES", "Filtrados: " + filtered.size() + " productos de " + category);
                    }
                }
                @Override
                public void onFailure(Call<ProductResponse> call, Throwable t) {
                    Log.d("CATEGORIES", "Error filtrando: " + t.getMessage());
                }
            });
        }
    }
    private void loadProducts() {
        Call<ProductResponse> call = RetrofitClient
                .getInstance()
                .getApiService()
                .getAllProducts(LIMIT, 0);
        call.enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    totalProducts = response.body().getTotal();

                    int currentSkip = response.body().getSkip();
                    int currentLimit = response.body().getLimit();
                    if (currentSkip + currentLimit < totalProducts) {
                        nextPageUrl = "products?limit=" + currentLimit + "&skip=" + (currentSkip + currentLimit);
                    } else {
                        nextPageUrl = null;
                    }

                    List<Product> posts = response.body().getProducts();
                    adapter = new ProductAdapter(posts, product -> {
                        ProductDetailFragment detailFragment = new ProductDetailFragment();
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("product", product);
                        detailFragment.setArguments(bundle);
                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment_container, detailFragment)
                                .addToBackStack(null)
                                .commit();
                    });
                    recyclerView.setAdapter(adapter);

                    Log.d("NETWORK", "Productos cargados: " + posts.size() + "/" + totalProducts);
                } else if (response.code() == 429) {
                    Toast.makeText(getContext(), R.string.error_too_many_requests, Toast.LENGTH_SHORT).show();
                } else {
                    Log.d("NETWORK", "onResponse Error: ");
                }
            }
            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                Log.d("NETWORK", "onFailure: " + t.getMessage());
            }
        });
    }

    private void searchProduct(String query) {
        RetrofitClient.getInstance().getApiService().searchProducts(query).enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> filteredProducts = response.body().getProducts();
                    adapter = new ProductAdapter(filteredProducts, product -> {
                        ProductDetailFragment detailFragment = new ProductDetailFragment();
                        Bundle bundle = new Bundle();
                        bundle.putSerializable("product", product);
                        detailFragment.setArguments(bundle);
                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment_container, detailFragment)
                                .addToBackStack(null)
                                .commit();
                    });
                    recyclerView.setAdapter(adapter);
                } else {
                    loadProducts();
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                Log.e("NETWORK", "onFailure: " + t.getMessage());
            }
        });
    }

    private void loadMoreProducts(String url) {
        isLoading = true;

        int limit = LIMIT;
        int skip = 0;
        try {
            String queryParams = url.split("\\?")[1];
            String[] params = queryParams.split("&");
            for (String param : params) {
                if (param.startsWith("limit=")) {
                    limit = Integer.parseInt(param.split("=")[1]);
                } else if (param.startsWith("skip=")) {
                    skip = Integer.parseInt(param.split("=")[1]);
                }
            }
        } catch (Exception e) {
            Log.e("ERROR", "Error parseando URL");
        }

        RetrofitClient.getInstance().getApiService().getAllProducts(limit, skip).enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                isLoading = false;
                if (response.isSuccessful() && response.body() != null) {
                    // Calcular la URL para la siguiente página
                    int currentSkip = response.body().getSkip();
                    int currentLimit = response.body().getLimit();
                    if (currentSkip + currentLimit < totalProducts) {
                        nextPageUrl = "products?limit=" + currentLimit + "&skip=" + (currentSkip + currentLimit);
                    } else {
                        nextPageUrl = null;
                    }

                    List<Product> newProducts = response.body().getProducts();
                    adapter.addProducts(newProducts);
                    Log.d("NETWORK", "Cargados " + newProducts.size() + " productos más");
                }
            }
            @Override
            public void onFailure(Call<ProductResponse> call, Throwable t) {
                isLoading = false;
                Log.d("NETWORK", "onFailure: " + t.getMessage());
            }
        });
    }
}