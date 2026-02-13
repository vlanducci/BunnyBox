package com.example.bunnybox.ui.main;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bunnybox.R;
import com.google.android.material.snackbar.Snackbar;

import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import jcifs.CIFSContext;
import jcifs.config.PropertyConfiguration;
import jcifs.context.BaseContext;
import jcifs.smb.NtlmPasswordAuthenticator;
import jcifs.smb.SmbFile;

public class MainMenuFragment extends Fragment {

    private RecyclerView recyclerView;
    private FileAdapter adapter;
    private List<SmbFile> fileList = new ArrayList<>();
    private SharedPreferences.Editor editor;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_main, container, false);

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("MyPrefs", getContext().MODE_PRIVATE);
        editor = sharedPreferences.edit();

        Button logoutButton = view.findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> logoutUser());

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FileAdapter(fileList, this::downloadFile);
        recyclerView.setAdapter(adapter);

        listFilesFromNAS();

        view.findViewById(R.id.fab).setOnClickListener(v -> {
            Snackbar.make(v, "Testing BunnyBox NAS", Snackbar.LENGTH_LONG)
                    .setAction("Action", null)
                    .show();
            Log.d("TEST", "FAB clicked");
            testNAS();
        });

        return view;
    }

    private void logoutUser() {
        editor.putString("username", "");
        editor.putString("password", "");
        editor.apply();
        Toast.makeText(getContext(), "Logged out", Toast.LENGTH_SHORT).show();
        requireActivity().getSupportFragmentManager().beginTransaction().replace(R.id.f_containerFull, new com.example.bunnybox.ui.login.LoginFragment(), "LoginFragment").commit();    }

    private void testNAS() {
        new Thread(() -> {
            try {
                String username = "admin";
                String password = "admin";
                String ip = "100.100.199.29";
                String sharedFolder = "shared";

                Properties prop = new Properties();
                CIFSContext context = new BaseContext(new PropertyConfiguration(prop))
                        .withCredentials(new NtlmPasswordAuthenticator(username, password));

                String smbUrl = "smb://" + ip + "/" + sharedFolder + "/";
                SmbFile folder = new SmbFile(smbUrl, context);

                SmbFile[] files = folder.listFiles();
                for (SmbFile file : files) {
                    Log.d("TEST", "File: " + file.getName());
                }

            } catch (MalformedURLException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void listFilesFromNAS() {
        new Thread(() -> {
            try {
                String username = "admin";
                String password = "admin";
                String ip = "100.100.199.29";
                String sharedFolder = "shared";

                Properties prop = new Properties();
                CIFSContext context = new BaseContext(new PropertyConfiguration(prop))
                        .withCredentials(new NtlmPasswordAuthenticator(username, password));

                String smbUrl = "smb://" + ip + "/" + sharedFolder + "/";
                SmbFile folder = new SmbFile(smbUrl, context);

                SmbFile[] files = folder.listFiles();
                fileList.clear();
                for (SmbFile file : files) {
                    fileList.add(file);
                }

                requireActivity().runOnUiThread(() -> adapter.notifyDataSetChanged());

            } catch (MalformedURLException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void downloadFile(SmbFile file) {
        new Thread(() -> {
            try {
                InputStream in = file.getInputStream();
                String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                        + "/" + file.getName();
                FileOutputStream out = new FileOutputStream(path);

                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                out.close();
                in.close();

                requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Downloaded: " + file.getName(), Toast.LENGTH_SHORT).show());

            } catch (Exception e) {
                e.printStackTrace();
                requireActivity().runOnUiThread(() ->
                        Toast.makeText(getContext(), "Failed to download " + file.getName(), Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}