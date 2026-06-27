package com.example.navigationview.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.navigationview.R;
import com.example.navigationview.adapters.EpisodeAdapter;
import com.example.navigationview.models.Episode;
import com.example.navigationview.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.navigationview.models.Character;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Callback;
import retrofit2.Call;
import retrofit2.Response;

public class CharacterDetailFragment extends Fragment {
    private Character character;
    private EpisodeAdapter episodeAdapter;
    private List<Episode> episodeList = new ArrayList<>();
    private ImageView ivDetailImage;
    private TextView tvName, tvStatus, tvSpecies, tvGender, tvOrigin, tvLocation;
    private FloatingActionButton btnFavorite;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.detail_view_chara, container, false);

        initViews(view);
        initFirebase();

        if (getArguments() != null) {
            character = (Character) getArguments().getSerializable("character");
            displayCharacterData();
            loadEpisodes();
            checkIfFavorite();
            setupFavoriteButton();
        }


        return view;

    }

    private void initFirebase() {
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() != null) {
            currentUserId = auth.getCurrentUser().getUid();
        } else {
            Toast.makeText(getContext(), R.string.error_no_user_id, Toast.LENGTH_LONG).show();
        }
    }

    private void initViews(View view) {
        ivDetailImage = view.findViewById(R.id.ivDetailImage);
        tvName = view.findViewById(R.id.tvDetailName);
        tvStatus = view.findViewById(R.id.tvDetailStatus);
        tvSpecies = view.findViewById(R.id.tvDetailSpecies);
        tvGender =  view.findViewById(R.id.tvDetailGender);
        tvOrigin = view.findViewById(R.id.tvDetailOrigin);
        tvLocation = view.findViewById(R.id.tvDetailLocation);

        btnFavorite = view.findViewById(R.id.btnFavorite);

        RecyclerView rvEpisodes = view.findViewById(R.id.recyclerViewEpisodes);
        rvEpisodes.setLayoutManager(new LinearLayoutManager(getContext()));
        episodeAdapter = new EpisodeAdapter(episodeList, episode -> {
            navigateToEpisodeDetail(episode);
        });

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> requireActivity().getOnBackPressedDispatcher().onBackPressed());

        rvEpisodes.setAdapter(episodeAdapter);
    }

    private void displayCharacterData() {
        tvName.setText(character.getName());
        tvStatus.setText(character.getStatus());
        tvSpecies.setText(character.getSpecies());
        tvGender.setText(character.getGender());
        tvOrigin.setText(character.getOrigin().getName());
        tvLocation.setText(character.getLocation().getName());

        Glide.with(this).load(character.getImage()).into(ivDetailImage);
    }

    private void setupFavoriteButton() {
        btnFavorite.setOnClickListener(v -> {
            if (currentUserId == null) {
                Toast.makeText(getContext(), R.string.error_login_required, Toast.LENGTH_SHORT).show();
                return;
            }
            toggleFavorite();
        });
    }

    private void toggleFavorite() {
        String favoriteDocId = String.valueOf(character.getId());

        db.collection("users")
                .document(currentUserId)
                .collection("favorites")
                .document(favoriteDocId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        removeFromFavorites(favoriteDocId);
                    } else {
                        saveToFavorites();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), R.string.error_checking_favorite, Toast.LENGTH_SHORT).show();
                });
    }


    private void saveToFavorites() {
        db.collection("users")
                .document(currentUserId)
                .collection("favorites")
                .document(String.valueOf(character.getId()))
                .set(character)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), getString(R.string.favorite_saved, character.getName()), Toast.LENGTH_SHORT).show();
                    updateFavoriteButtonUI(true);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), getString(R.string.error_saving_favorite, e.getMessage()), Toast.LENGTH_SHORT).show();
                });
    }

    private void removeFromFavorites(String favoriteId) {
        db.collection("users")
                .document(currentUserId)
                .collection("favorites")
                .document(favoriteId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), getString(R.string.favorite_removed, character.getName()), Toast.LENGTH_SHORT).show();
                    updateFavoriteButtonUI(false);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), getString(R.string.error_removing_favorite, e.getMessage()), Toast.LENGTH_SHORT).show();
                });
    }

    private void checkIfFavorite() {
        if (currentUserId == null) return;

        db.collection("users")
                .document(currentUserId)
                .collection("favorites")
                .document(String.valueOf(character.getId()))
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    boolean isFavorite = documentSnapshot.exists();
                    updateFavoriteButtonUI(isFavorite);

                })
                .addOnFailureListener(e -> {
                    updateFavoriteButtonUI(false);
                });
    }

    private void updateFavoriteButtonUI(boolean isFavorite) {
        if (isFavorite) {
            btnFavorite.setColorFilter(ContextCompat.getColor(requireContext(), R.color.red));
        } else {
            btnFavorite.setColorFilter(ContextCompat.getColor(requireContext(), R.color.black));
        }
    }



    private void loadEpisodes() {
        for (String url : character.getEpisode()) {
            fetchEpisodeData(url);
        }
    }

    private void fetchEpisodeData(String url) {
        RetrofitClient.getInstance().getApiService().getEpisodeByUrl(url).enqueue(new Callback<Episode>() {
            @Override
            public void onResponse(Call<Episode> call, Response<Episode> response) {
                if (response.isSuccessful() && response.body() != null) {

                    episodeList.add(response.body());
                    episodeAdapter.notifyItemInserted(episodeList.size() - 1);
                }  else if (response.code() == 429) {
                    Toast.makeText(getContext(), R.string.error_too_many_requests, Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Episode> call, Throwable t) {
                Log.e("CharacterDetail", "Failed to fetch episode: " + url, t);
            }
        });
    }

    private void navigateToEpisodeDetail(Episode episode) {

        EpisodeDetailFragment fragment = new EpisodeDetailFragment();

        Bundle bundle = new Bundle();
        bundle.putSerializable("episode", episode);

        fragment.setArguments(bundle);

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
