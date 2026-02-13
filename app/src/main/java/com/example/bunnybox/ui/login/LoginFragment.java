package com.example.bunnybox.ui.login;
import com.example.bunnybox.R;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.net.MalformedURLException;
import java.util.Properties;

import jcifs.CIFSContext;
import jcifs.config.PropertyConfiguration;
import jcifs.context.BaseContext;
import jcifs.smb.NtlmPasswordAuthenticator;
import jcifs.smb.SmbFile;

public class LoginFragment extends Fragment {

    private EditText userNameEditText;
    private EditText passwordText;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.login_main, container, false);

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();

        userNameEditText = view.findViewById(R.id.usernameEditText);
        passwordText = view.findViewById(R.id.passwordEditText);
        Button saveButton = view.findViewById(R.id.saveUserButton);

        saveButton.setOnClickListener(v -> {
            String enteredUsername = userNameEditText.getText().toString();
            String enteredPassword = passwordText.getText().toString();

            if (!enteredPassword.isEmpty()) {
                validateUser(enteredUsername, enteredPassword, success -> {
                    if (success) {
                        editor.putString("username", enteredUsername);
                        editor.putString("password", enteredPassword);
                        editor.apply();

                        // Navigate to MainMenuFragment
                        requireActivity().getSupportFragmentManager()
                                .beginTransaction()
                                .replace(R.id.f_containerFull, new com.example.bunnybox.ui.main.MainMenuFragment(), "MainMenuFragment")
                                .addToBackStack(null)
                                .commit();
                    } else {
                        requireActivity().runOnUiThread(() ->
                                passwordText.setError("Incorrect Credentials"));
                    }
                });
            } else {
                passwordText.setError("Password cannot be empty");
            }
        });
        return view;
    }

    // Update validateUser to take a callback
    private void validateUser(String username, String password, UserValidationCallback callback) {
        new Thread(() -> {
            boolean result = false;
            try {
                String ip = "100.100.199.29";
                String sharedFolder = "shared";

                Properties prop = new Properties();
                CIFSContext context = new BaseContext(new PropertyConfiguration(prop))
                        .withCredentials(new NtlmPasswordAuthenticator(username, password));

                String smbUrl = "smb://" + ip + "/" + sharedFolder + "/";
                SmbFile folder = new SmbFile(smbUrl, context);

                SmbFile[] files = folder.listFiles();
                if (files.length != 0) {
                    result = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            boolean finalResult = result;
            requireActivity().runOnUiThread(() -> callback.onResult(finalResult));
        }).start();
    }

    // Callback interface
    interface UserValidationCallback {
        void onResult(boolean success);
    }
}