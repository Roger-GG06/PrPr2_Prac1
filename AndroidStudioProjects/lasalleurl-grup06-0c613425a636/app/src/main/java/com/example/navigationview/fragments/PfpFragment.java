package com.example.navigationview.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.example.navigationview.R;
import com.example.navigationview.activities.MainActivity;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Objects;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link PfpFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class PfpFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    private TextView tvMail;
    private TextView tvName;
    private Button btnLogout;

    public PfpFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment PfpFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static PfpFragment newInstance(String param1, String param2) {
        PfpFragment fragment = new PfpFragment();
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
        // Inflate the layout for this fragment

        View view = inflater.inflate(R.layout.fragment_pfp, container, false);


        tvMail = view.findViewById(R.id.tvPfpMail);
        btnLogout = view.findViewById(R.id.btnPfpLogout);

        tvMail.setText(Objects.requireNonNull(FirebaseAuth.getInstance().getCurrentUser()).getEmail());

        btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut(); // LogOut

            Intent intent = new Intent(getActivity(), MainActivity.class);

            startActivity(intent);
            requireActivity().finish(); // Cierra la Actividad padre

        });


        return view;
    }
}