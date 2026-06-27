package com.example.navigationview.network;

import com.example.navigationview.models.Category;
import com.example.navigationview.models.Product;
import com.example.navigationview.models.ProductResponse;
import com.example.navigationview.models.CategoryResponse;
import com.example.navigationview.models.LoginRequest;
import com.example.navigationview.models.LoginResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
import retrofit2.http.Url;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface ApiService {

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);


    @GET("products")
    Call<ProductResponse> getAllProducts(
            @Query("limit") int limit,
            @Query("skip") int skip
    );

    @GET("products")
    Call<ProductResponse> getAllProducts();


    @GET("products/{id}")
    Call<Product> getProductById(@Path("id") int id);

    @GET("products/search")
    Call<ProductResponse> searchProducts(@Query("q") String query);

    @GET("products/categories")
    Call<List<Category>> getCategories();

    @GET("products/category/{category}")
    Call<ProductResponse> getProductsByCategory(@Path("category") String category);

    @GET
    Call<ProductResponse> getNextPage(@Url String url);
}