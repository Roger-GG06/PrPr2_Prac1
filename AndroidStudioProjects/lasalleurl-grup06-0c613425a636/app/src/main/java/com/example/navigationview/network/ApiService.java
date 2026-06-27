package com.example.navigationview.network;

import com.example.navigationview.models.Character;
import com.example.navigationview.models.CharacterResponse;
import com.example.navigationview.models.Episode;
import com.example.navigationview.models.EpisodeResponse;
import com.example.navigationview.models.Location;
import com.example.navigationview.models.LocationResponse;
import com.example.navigationview.models.LoginRequest;
import com.example.navigationview.models.LoginResponse;


import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.Url;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;


public interface ApiService {

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);
    @GET("api/character")
    Call<CharacterResponse> getAllCharacters();

    @GET("api/character")
    Call<CharacterResponse> getCharactersByName(@Query("name") String name);

    @GET("api/episode")
    Call<EpisodeResponse> getAllEpisodes();

    @GET("api/location")
    Call<LocationResponse> getAllLocations();

    @GET
    Call<CharacterResponse> getNextPage(@Url String url);

    @GET
    Call<LocationResponse> getNextPageLocation(@Url String url);

    @GET
    Call<Episode> getEpisodeByUrl(@Url String url);

    @GET
    Call<Character> getCharacterByUrl(@Url String url);

}
