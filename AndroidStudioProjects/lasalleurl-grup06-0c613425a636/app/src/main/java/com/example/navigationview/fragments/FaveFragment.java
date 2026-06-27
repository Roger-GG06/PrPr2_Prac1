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
import com.example.navigationview.R;
import com.example.navigationview.network.RetrofitClient;
import com.example.navigationview.adapters.CharacterAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;


import java.util.ArrayList;
import java.util.List;

import retrofit2.Callback;

import retrofit2.Call;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link HomeFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class FaveFragment extends Fragment {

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

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUserId;


    public FaveFragment() {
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
    public static FaveFragment newInstance(String param1, String param2) {
        FaveFragment fragment = new FaveFragment();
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
        initFirebase();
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
                if (!recyclerView.canScrollVertically(1)) {
                    if (nextPageUrl != null) {
                        loadMoreCharacters(nextPageUrl);
                    }
                }
            }
        });

        loadCharacters(recyclerView);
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


    private void loadCharacters(RecyclerView recyclerView) {
        if (currentUserId == null) {
            Log.e("Characters", "currentUserId es null");
            return;
        }

        db.collection("users")
                .document(currentUserId)
                .collection("favorites")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Character> characters = new ArrayList<>();
                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        Character character = document.toObject(Character.class);
                        if (character != null) {
                            characters.add(character);
                        } else {
                        }
                    }

                    adapter = new CharacterAdapter(characters, character -> {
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

                    Toast.makeText(getContext(), getString(R.string.favorites_count, characters.size()), Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), getString(R.string.error_with_reason, e.getMessage()), Toast.LENGTH_LONG).show();
                });
    }

    private void searchCharacter(String query, RecyclerView recyclerView) {
        if (currentUserId == null) {
            Log.e("Characters", "currentUserId es null");
            Toast.makeText(getContext(), R.string.error_user_not_authenticated, Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("users")
                .document(currentUserId)
                .collection("favorites")
                .orderBy("name")
                .startAt(query)
                .endAt(query + "\uf8ff")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Character> filteredCharacters = new ArrayList<>();

                    for (DocumentSnapshot document : queryDocumentSnapshots) {
                        Character character = document.toObject(Character.class);
                        if (character != null) {
                            filteredCharacters.add(character);
                        }
                    }

                    if (!filteredCharacters.isEmpty()) {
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

                    Log.d("Characters", "Búsqueda encontrada: " + filteredCharacters.size());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), R.string.error_nothing_found, Toast.LENGTH_SHORT).show();
                    loadCharacters(recyclerView);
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
                }  else if (response.code() == 429) {
                    Toast.makeText(getContext(), R.string.error_too_many_requests, Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<CharacterResponse> call, Throwable t) {
                isLoading = false;
            }
        });
    }

}
