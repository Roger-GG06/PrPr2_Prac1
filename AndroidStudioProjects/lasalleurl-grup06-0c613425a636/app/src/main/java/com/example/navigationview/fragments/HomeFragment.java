package com.example.navigationview.fragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import com.example.navigationview.models.Character;
import com.example.navigationview.models.CharacterResponse;
import com.example.navigationview.models.Episode;
import com.example.navigationview.R;
import com.example.navigationview.models.EpisodeResponse;
import com.example.navigationview.network.RetrofitClient;
import com.example.navigationview.adapters.CharacterAdapter;

import java.util.List;

import retrofit2.Callback;

import retrofit2.Call;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class HomeFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private EditText search;
    private String nextPageUrl = null;
    private boolean isLoading = false;
    private CharacterAdapter adapter;

    public HomeFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment HomeFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static HomeFragment newInstance(String param1, String param2) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewCharacters);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        search = view.findViewById(R.id.etSearch);
        search.setOnEditorActionListener((v, actionId, event) -> {
            String query = search.getText().toString().trim();
            searchCharacter(query, recyclerView);
            return true;
        });

        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (!isLoading && !recyclerView.canScrollVertically(1)) {
                    if (nextPageUrl != null) {
                        loadMoreCharacters(nextPageUrl);
                    }
                }
            }
        });

        loadCharacters(recyclerView);
        loadEpisodes();
        return view;
    }


    private void loadCharacters(RecyclerView recyclerView) {
        Call<CharacterResponse> call = RetrofitClient
                .getInstance()
                .getApiService()
                .getAllCharacters();
        call.enqueue(new Callback<CharacterResponse>() {
            @Override
            public void onResponse(Call<CharacterResponse> call, Response<CharacterResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    nextPageUrl = response.body().getInfo().getNext();
                    List<Character> posts =  response.body().getResults();
                    adapter = new CharacterAdapter(posts, character -> {

                        CharacterDetailFragment detailFragment = new CharacterDetailFragment();

                        Bundle bundle = new Bundle();
                        bundle.putSerializable("character", character);
                        detailFragment.setArguments(bundle);

                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment_container, detailFragment)
                                .addToBackStack(null)
                                .commit();
                    });
                    recyclerView.setAdapter(adapter);

                    Log.d("NETWORK", posts.toString());
                } else if (response.code() == 429) {
                    Toast.makeText(getContext(), R.string.error_too_many_requests, Toast.LENGTH_SHORT).show();
                } else {
                    Log.d("NETWORK", "onResponse Error: ");
                }
            }
            @Override
            public void onFailure(Call<CharacterResponse> call, Throwable t) {
                Log.d("NETWORK", "onFailure: ");

            }
        });
    }


    private void searchCharacter(String query, RecyclerView recyclerView ) {
        RetrofitClient.getInstance().getApiService().getCharactersByName(query).enqueue(new Callback<CharacterResponse>() {
            @Override
            public void onResponse(Call<CharacterResponse> call, Response<CharacterResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Character> filteredCharacters = response.body().getResults();
                    adapter = new CharacterAdapter(filteredCharacters, character -> {

                        CharacterDetailFragment detailFragment = new CharacterDetailFragment();

                        Bundle bundle = new Bundle();
                        bundle.putSerializable("character", character);
                        detailFragment.setArguments(bundle);

                        getParentFragmentManager().beginTransaction()
                                .replace(R.id.fragment_container, detailFragment)
                                .addToBackStack(null)
                                .commit();
                    });
                    recyclerView.setAdapter(adapter);
                } else {
                    loadCharacters(recyclerView);
                }
            }

            @Override
            public void onFailure(Call<CharacterResponse> call, Throwable t) {
                Log.e("NETWORK", "onFailure");
            }
        });
    }

    private void loadEpisodes() {
        Call<EpisodeResponse> call = RetrofitClient
                .getInstance()
                .getApiService()
                .getAllEpisodes();
        call.enqueue(new Callback<EpisodeResponse>() {
            @Override
            public void onResponse(Call<EpisodeResponse> call, Response<EpisodeResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Episode> posts = response.body().getResults();
                    Log.d("NETWORK", posts.toString());
                } else {
                    Log.d("NETWORK", "onResponse Error: ");
                }
            }
            @Override
            public void onFailure(Call<EpisodeResponse> call, Throwable t) {
                Log.d("NETWORK", "onFailure: ");

            }
        });
    }

    private void loadMoreCharacters(String url) {
        isLoading = true;
        RetrofitClient.getInstance().getApiService().getNextPage(url).enqueue(new Callback<CharacterResponse>() {
            @Override
            public void onResponse(Call<CharacterResponse> call, Response<CharacterResponse> response) {
                isLoading = false;
                if (response.isSuccessful() && response.body() != null) {
                    nextPageUrl = response.body().getInfo().getNext();
                    List<Character> newCharacters = response.body().getResults();
                    adapter.addCharacters(newCharacters);
                }
            }
            @Override
            public void onFailure(Call<CharacterResponse> call, Throwable t) {
                isLoading = false;
            }
        });
    }

}
