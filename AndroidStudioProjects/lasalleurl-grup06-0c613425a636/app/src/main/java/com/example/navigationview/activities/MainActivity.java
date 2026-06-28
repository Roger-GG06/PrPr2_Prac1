package com.example.navigationview.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.navigationview.R;
import com.example.navigationview.network.ApiClient;
import com.example.navigationview.network.ApiService;

import com.example.navigationview.models.LoginRequest;
import com.example.navigationview.models.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MainActivity extends AppCompatActivity  {
    private Button Login;
    private EditText etUsername;
    private EditText etPassword;
    private SharedPreferences sharedPreferences;


    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        sharedPreferences = getSharedPreferences("SalleMarketPrefs", MODE_PRIVATE);

        if (sharedPreferences.getBoolean("isLoggedIn", false)) {
            startActivity(new Intent(this, TabBarActivity.class));
            finish();
            return;
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainLogin), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        sharedPreferences = getSharedPreferences("SalleMarketPrefs", MODE_PRIVATE);

        etUsername = findViewById(R.id.username);
        etPassword = findViewById(R.id.password);
        Login = findViewById(R.id.btnLogin);

        Login.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this,
                        R.string.error_invalid_credentials,
                        Toast.LENGTH_SHORT).show();
            } else {
                loginUser(username, password);
            }
        });
    }

    private void loginUser(String username, String password) {
        LoginRequest loginRequest = new LoginRequest(username, password);

        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Call<LoginResponse> call = apiService.login(loginRequest);

        call.enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse userData = response.body();

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putBoolean("isLoggedIn", true);
                    editor.putInt("userId", userData.getId());
                    editor.putString("username", userData.getUsername());
                    editor.putString("email", userData.getEmail());
                    editor.putString("firstName", userData.getFirstName());
                    editor.putString("lastName", userData.getLastName());
                    String balanceKey = "balance_" + userData.getId();
                    if (!sharedPreferences.contains(balanceKey)) {
                        editor.putFloat(balanceKey, 1000.0f);
                    }

                    editor.apply();

                    Log.d("LOGIN", "firstName: " + sharedPreferences.getString("firstName", "NULL"));
                    Log.d("LOGIN", "lastName: " + sharedPreferences.getString("lastName", "NULL"));
                    Log.d("LOGIN", "username: " + sharedPreferences.getString("username", "NULL"));
                    Log.d("LOGIN", "email: " + sharedPreferences.getString("email", "NULL"));

                    Toast.makeText(MainActivity.this,
                            "Benvingut/da " + userData.getFirstName() + "!",
                            Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(MainActivity.this, TabBarActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Usuari o contrasenya incorrectes",
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Error de connexió: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

}
