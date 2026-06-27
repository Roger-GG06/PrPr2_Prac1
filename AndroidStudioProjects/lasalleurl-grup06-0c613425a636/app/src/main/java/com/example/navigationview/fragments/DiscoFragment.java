package com.example.navigationview.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.navigationview.adapters.LocationAdapter;
import com.example.navigationview.models.Location;
import com.example.navigationview.R;
import com.example.navigationview.models.LocationResponse;
import com.example.navigationview.network.RetrofitClient;

import java.util.List;

import retrofit2.Callback;

import retrofit2.Call;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link DiscoFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class DiscoFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public DiscoFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment DiscoFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static DiscoFragment newInstance(String param1, String param2) {
        DiscoFragment fragment = new DiscoFragment();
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
        View view =  inflater.inflate(R.layout.fragment_disco, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewLocations);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        loadLocations(recyclerView);
        return view;
    }

    private void loadLocations(RecyclerView recyclerView) {
        Call<LocationResponse> call = RetrofitClient
                .getInstance()
                .getApiService()
                .getAllLocations();
        call.enqueue(new Callback<LocationResponse>() {
            @Override
            public void onResponse(Call<LocationResponse> call, Response<LocationResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Location> posts = response.body().getResults();
                    LocationAdapter adapter = new LocationAdapter(posts);
                    recyclerView.setAdapter(adapter);

                    Log.d("NETWORK", posts.toString());
                } else if (response.code() == 429) {
                    Toast.makeText(getContext(), R.string.error_too_many_requests, Toast.LENGTH_SHORT).show();
                }
                else {
                    Log.d("NETWORK", "onResponse Error: ");
                }
            }
            @Override
            public void onFailure(Call<LocationResponse> call, Throwable t) {
                Log.d("NETWORK", "onFailure: ");

            }
        });
    }
}