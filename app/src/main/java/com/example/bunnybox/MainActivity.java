package com.example.bunnybox;

import android.os.Bundle;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        Log.d("TEST", "1");


        // Only replace fragments if this is the first creation
        if (savedInstanceState == null) {
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
            username = sharedPreferences.getString("username", null);

            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            Log.d("TEST", "2");


            if (username == null) {
                // Load LoginFragment / UserCreationFragment if username is not set
                transaction.replace(R.id.f_containerFull, new com.example.bunnybox.ui.login.LoginFragment(), "LoginFragment");
                Log.d("TEST", "3");

            } else {
                // Load MainMenuFragment if username is set
                transaction.replace(R.id.f_containerFull, new com.example.bunnybox.ui.main.MainMenuFragment(), "MainMenuFragment");
                Log.d("TEST", "4");

            }

            transaction.commit();
        }
    }
}