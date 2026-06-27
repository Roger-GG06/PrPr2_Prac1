package com.example.navigationview.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.navigationview.R;
import com.example.navigationview.adapters.CharacterAdapterJr;
import com.example.navigationview.models.Character;
import com.example.navigationview.models.Episode;
import com.example.navigationview.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EpisodeDetailFragment extends Fragment {
    private Episode episode;
    private CharacterAdapterJr charAdapter;
    private List<Character> characterList = new ArrayList<>();
    private List<String> characterUrls;
    private int currentIndex = 0;
    private boolean isLoading = false;
    private TextView tvTitle, tvOrder, tvDate;
    private RecyclerView rvCharacters;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.detail_episode, container, false);

        initViews(view);

        if (getArguments() != null) {

            episode = (Episode) getArguments().getSerializable("episode");
            displayCharacterData();
            characterUrls = episode.getCharacters();
            loadChar();
        }

        return view;
    }

    private void initViews(View view) {
        tvTitle = view.findViewById(R.id.tvTitle);
        tvOrder = view.findViewById(R.id.tvSubtitle);
        tvDate = view.findViewById(R.id.tvDate);


        rvCharacters = view.findViewById(R.id.recyclerViewCharacters);
        rvCharacters.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        charAdapter = new CharacterAdapterJr(characterList, character -> {
            navigateToCharacterDetail(character);
        });

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());

        rvCharacters.setAdapter(charAdapter);

        rvCharacters.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {

                if (!recyclerView.canScrollHorizontally(1)) {
                    if (!isLoading) {
                        isLoading = true;
                        loadChar();
                    }
                }
            }
        });

    }

    private void displayCharacterData() {
        tvTitle.setText(episode.getName());
        tvOrder.setText(episode.getEpisode());
        tvDate.setText(episode.getAir_date());
    }

    private void loadChar() {
        if (currentIndex >= characterUrls.size()) {
            return;
        }
        int end = Math.min(currentIndex + 5, characterUrls.size());

        List<String> page = characterUrls.subList(currentIndex, end);

        loadNextCharacter(page, 0);
    }

    private void loadNextCharacter(List<String> page, int index) {
        if (index >= page.size()) {
            currentIndex += page.size();
            isLoading = false;
            return;
        }

        String url = page.get(index);

        RetrofitClient.getInstance()
                .getApiService()
                .getCharacterByUrl(url)
                .enqueue(new Callback<Character>() {
                    @Override
                    public void onResponse(Call<Character> call, Response<Character> response) {
                        if (response.isSuccessful() && response.body() != null) {

                            characterList.add(response.body());
                            charAdapter.notifyItemInserted(characterList.size() - 1);
                        } else if (response.code() == 429) {
                            Toast.makeText(getContext(), R.string.error_too_many_requests, Toast.LENGTH_SHORT).show();
                        }

                        loadNextCharacter(page, index + 1);
                    }

                    @Override
                    public void onFailure(Call<Character> call, Throwable t) {
                        Log.e("EpisodeDetail", "Error loading: " + url, t);

                        loadNextCharacter(page, index + 1);
                    }
                });
    }

    private void navigateToCharacterDetail(Character character) {

        CharacterDetailFragment fragment = new CharacterDetailFragment();

        Bundle bundle = new Bundle();
        bundle.putSerializable("character", character);

        fragment.setArguments(bundle);

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

}
