package com.example.navigationview.activities;

import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.navigationview.fragments.CartFragment;
import com.example.navigationview.fragments.DiscoFragment;
import com.example.navigationview.fragments.FaveFragment;
import com.example.navigationview.fragments.HomeFragment;
import com.example.navigationview.fragments.PfpFragment;
import com.example.navigationview.fragments.QuizFragment;
import com.example.navigationview.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class TabBarActivity extends AppCompatActivity {
    BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottom_nav);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();

            if(id == R.id.menu_home){
                selectedFragment = new HomeFragment();
            } else if(id == R.id.menu_profile){
                selectedFragment = new PfpFragment();
            } else if(id == R.id.menu_favorites){
                selectedFragment = new FaveFragment();
            } else if(id == R.id.menu_cart){
                selectedFragment = new CartFragment();
            }

            if(selectedFragment != null){
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment).commit();
            }
            return true;
        });

        if(savedInstanceState == null){
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment()).commit();
        }
    }
}