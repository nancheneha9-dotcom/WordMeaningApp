package com.example.wordmeaningapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.wordmeaningapp.utils.MLKitTranslationManager;
import com.example.wordmeaningapp.utils.PreferenceManager;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private TextView tvSelectedFile;
    private ActivityResultLauncher<String[]> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PreferenceManager prefs = new PreferenceManager(this);
        AppCompatDelegate.setDefaultNightMode(
                prefs.isNightMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
        setContentView(R.layout.activity_main);

        Button btnPickFile = findViewById(R.id.btnPickFile);
        tvSelectedFile = findViewById(R.id.tvSelectedFile);

        // ✅ Pre-download German ML model in background when app opens
        MLKitTranslationManager.preDownloadGermanModel(
                new MLKitTranslationManager.ModelReadyCallback() {
                    @Override
                    public void onReady() {
                        Log.d(TAG, "German ML model ready for offline translation");
                    }

                    @Override
                    public void onFailure(String error) {
                        // Not a critical failure — will retry when user selects a word
                        Log.w(TAG, "German ML model pre-download failed: " + error);
                    }
                }
        );

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri != null) {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                        String fileName = getFileNameFromUri(uri);
                        tvSelectedFile.setText("Selected: " + fileName);

                        Intent intent = new Intent(this, DocumentReaderActivity.class);
                        intent.putExtra("fileUri", uri.toString());
                        intent.putExtra("fileName", fileName);
                        startActivity(intent);
                    }
                }
        );

        btnPickFile.setOnClickListener(v ->
                filePickerLauncher.launch(new String[]{
                        "application/pdf",
                        "text/plain",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                        "application/msword"
                })
        );
    }

    private String getFileNameFromUri(Uri uri) {
        String path = uri.getLastPathSegment();
        if (path != null && path.contains("/")) {
            return path.substring(path.lastIndexOf("/") + 1);
        }
        return path != null ? path : "document";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MLKitTranslationManager.close();
    }
}