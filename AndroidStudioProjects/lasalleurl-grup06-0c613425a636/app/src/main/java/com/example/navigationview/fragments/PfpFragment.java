package com.example.navigationview.fragments;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import com.example.navigationview.R;
import com.example.navigationview.activities.MainActivity;

public class PfpFragment extends Fragment {

    private TextView tvPfpNameSurname, tvPfpUser, tvPfpBalance, tvUsernameValue, tvEmailValue;
    private Button btnLogout;
    private SharedPreferences sharedPreferences;

    public PfpFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pfp, container, false);

        initViews(view);
        initSharedPreferences();
        loadUserData();

        btnLogout.setOnClickListener(v -> logout());

        return view;
    }

    private void initViews(View view) {
        tvPfpNameSurname = view.findViewById(R.id.tvPfpNameSurname);
        tvPfpUser = view.findViewById(R.id.tvPfpUser);
        tvPfpBalance = view.findViewById(R.id.tvPfpBalance);
        tvUsernameValue = view.findViewById(R.id.tvUsernameValue);
        tvEmailValue = view.findViewById(R.id.tvEmailValue);
        btnLogout = view.findViewById(R.id.btnPfpLogout);
    }

    private void initSharedPreferences() {
        sharedPreferences = requireContext().getSharedPreferences("SalleMarketPrefs", android.content.Context.MODE_PRIVATE);
    }

    private void loadUserData() {
        try {
            String firstName = sharedPreferences.getString("firstName", "Name");
            String lastName = sharedPreferences.getString("lastName", "Surname");
            String username = sharedPreferences.getString("username", "User");
            String email = sharedPreferences.getString("email", "email@gmail.com");

            Log.d("PFP", "firstName: " + sharedPreferences.getString("firstName", "NULL"));
            Log.d("PFP", "lastName: " + sharedPreferences.getString("lastName", "NULL"));
            Log.d("PFP", "username: " + sharedPreferences.getString("username", "NULL"));
            Log.d("PFP", "email: " + sharedPreferences.getString("email", "NULL"));

            String balanceKey = "balance_" + sharedPreferences.getInt("userId", -1);
            float balance = sharedPreferences.getFloat(balanceKey, 1000.0f);

            tvPfpNameSurname.setText(firstName + " " + lastName);
            tvPfpUser.setText("@"+ username);
            tvPfpBalance.setText(String.format("%.2f €", balance));
            tvUsernameValue.setText(username);
            tvEmailValue.setText(email);

            Log.e("PFP_ERROR", "🔥 Datos mostrados correctamente");
        } catch (Exception e) {
            Log.e("PFP_ERROR", "❌ Error en loadUserData: " + e.getMessage());
        }
    }

    private void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", false);
        editor.remove("firstName");
        editor.remove("lastName");
        editor.remove("username");
        editor.remove("email");
        editor.remove("password");
        editor.apply();

        Intent intent = new Intent(getActivity(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    public void updateBalance(float newBalance) {
        SharedPreferences.Editor editor = sharedPreferences.edit();

        String balanceKey = "balance_" + sharedPreferences.getInt("userId", -1);
        editor.putFloat(balanceKey, newBalance);
        editor.apply();

        if (tvPfpBalance != null) {
            tvPfpBalance.setText(String.format("%.2f €", newBalance));
        }
    }
}