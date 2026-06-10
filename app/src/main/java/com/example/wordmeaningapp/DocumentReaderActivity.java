package com.example.wordmeaningapp;

import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.TextWatcher;
import android.text.style.BackgroundColorSpan;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.example.wordmeaningapp.db.AppDatabase;
import com.example.wordmeaningapp.db.SavedWord;
import com.example.wordmeaningapp.db.SavedWordDao;
import com.example.wordmeaningapp.model.ParsedDefinition;
import com.example.wordmeaningapp.utils.DefinitionFetcher;
import com.example.wordmeaningapp.utils.FileUtils;
import com.example.wordmeaningapp.utils.PreferenceManager;
import com.example.wordmeaningapp.utils.SearchHighlighter;
import com.example.wordmeaningapp.utils.TTSManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DocumentReaderActivity extends AppCompatActivity {

    private TextView tvDocumentContent;
    private Button btnToggleLanguage;
    private LinearLayout searchBar;
    private EditText etSearch;
    private TextView tvSearchCount;

    private String fullText = "";
    private boolean isGerman = false;

    private PreferenceManager preferenceManager;
    private TTSManager ttsManager;
    private SearchHighlighter searchHighlighter;
    private SavedWordDao savedWordDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferenceManager = new PreferenceManager(this);

        // Apply saved night mode
        AppCompatDelegate.setDefaultNightMode(
                preferenceManager.isNightMode()
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        setContentView(R.layout.activity_document_reader);

        // Init components
        tvDocumentContent = findViewById(R.id.tvDocumentContent);
        btnToggleLanguage = findViewById(R.id.btnToggleLanguage);
        searchBar         = findViewById(R.id.searchBar);
        etSearch          = findViewById(R.id.etSearch);
        tvSearchCount     = findViewById(R.id.tvSearchCount);

        ImageButton btnPrevMatch   = findViewById(R.id.btnPrevMatch);
        ImageButton btnNextMatch   = findViewById(R.id.btnNextMatch);
        ImageButton btnCloseSearch = findViewById(R.id.btnCloseSearch);

        ttsManager        = new TTSManager(this);
        searchHighlighter = new SearchHighlighter(tvDocumentContent);
        savedWordDao      = AppDatabase.getInstance(this).savedWordDao();

        // Restore preferences
        isGerman = preferenceManager.isGerman();
        tvDocumentContent.setTextSize(preferenceManager.getFontSize());
        updateToggleButton();

        String fileUriStr = getIntent().getStringExtra("fileUri");
        String fileName   = getIntent().getStringExtra("fileName");
        setTitle(fileName != null ? fileName : "Document");

        if (fileUriStr != null) loadDocument(Uri.parse(fileUriStr));

        // Language toggle
        btnToggleLanguage.setOnClickListener(v -> {
            isGerman = !isGerman;
            preferenceManager.setGerman(isGerman);
            updateToggleButton();
            Toast.makeText(this,
                    "Dictionary: " + (isGerman ? "German 🇩🇪" : "English 🇬🇧"),
                    Toast.LENGTH_SHORT).show();
        });

        // Search bar
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int matches = searchHighlighter.highlight(s.toString());
                tvSearchCount.setText(matches > 0
                        ? "1/" + matches : (s.length() > 0 ? "0 found" : ""));
            }
        });

        btnPrevMatch.setOnClickListener(v -> {
            int idx = searchHighlighter.previousMatch();
            if (idx >= 0) {
                tvSearchCount.setText((idx + 1) + "/"
                        + searchHighlighter.getMatchCount());
            }
        });

        btnNextMatch.setOnClickListener(v -> {
            int idx = searchHighlighter.nextMatch();
            if (idx >= 0) {
                tvSearchCount.setText((idx + 1) + "/"
                        + searchHighlighter.getMatchCount());
            }
        });

        btnCloseSearch.setOnClickListener(v -> {
            searchBar.setVisibility(View.GONE);
            etSearch.setText("");
            searchHighlighter.clear();
            tvDocumentContent.setText(fullText);
        });

        // Word selection
        tvDocumentContent.setCustomSelectionActionModeCallback(new ActionMode.Callback() {
            @Override
            public boolean onCreateActionMode(ActionMode mode, Menu menu) {
                menu.add(0, 1001, 0, "📖 Meaning");
                menu.add(0, 1002, 1, "🔊 Pronounce");
                menu.add(0, 1003, 2, "💾 Save");
                return true;
            }

            @Override
            public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
                return false;
            }

            @Override
            public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
                int start = tvDocumentContent.getSelectionStart();
                int end   = tvDocumentContent.getSelectionEnd();
                if (start < 0 || end <= start) return false;

                String selectedText = tvDocumentContent.getText()
                        .subSequence(start, end).toString().trim();
                String word = selectedText.replaceAll(
                        "[^a-zA-ZäöüÄÖÜß\\-]", "");

                if (word.isEmpty()) {
                    Toast.makeText(DocumentReaderActivity.this,
                            "Please select a valid word", Toast.LENGTH_SHORT).show();
                    mode.finish();
                    return true;
                }

                int id = item.getItemId();
                if (id == 1001) {
                    showDefinitionSheet(word);
                    highlightWord(start, end);
                } else if (id == 1002) {
                    ttsManager.speak(word, isGerman);
                    Toast.makeText(DocumentReaderActivity.this,
                            "🔊 " + word, Toast.LENGTH_SHORT).show();
                } else if (id == 1003) {
                    quickSaveWord(word);
                }

                mode.finish();
                return true;
            }

            @Override public void onDestroyActionMode(ActionMode mode) {}
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 2001, 0, "🔍 Find");
        menu.add(0, 2002, 1, "🔤 Font Size");
        menu.add(0, 2003, 2, "🌙 Night Mode");
        menu.add(0, 2004, 3, "📚 Saved Words");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == 2001) {
            toggleSearchBar();
        } else if (id == 2002) {
            showFontSizeDialog();
        } else if (id == 2003) {
            toggleNightMode();
        } else if (id == 2004) {
            startActivity(new android.content.Intent(this,
                    com.example.wordmeaningapp.utils.SavedWordsActivity.class));
        }
        return true;
    }

    private void toggleSearchBar() {
        if (searchBar.getVisibility() == View.GONE) {
            searchBar.setVisibility(View.VISIBLE);
            etSearch.requestFocus();
        } else {
            searchBar.setVisibility(View.GONE);
            etSearch.setText("");
            tvDocumentContent.setText(fullText);
        }
    }

    private void showFontSizeDialog() {
        View dialogView = LayoutInflater.from(this)
                .inflate(R.layout.dialog_font_size, null);
        SeekBar seekBar    = dialogView.findViewById(R.id.seekBarFont);
        TextView tvPreview = dialogView.findViewById(R.id.tvFontPreview);

        float currentSize = preferenceManager.getFontSize();
        // SeekBar: 0–100 maps to 12sp–30sp
        seekBar.setMax(18);
        seekBar.setProgress((int)(currentSize - 12));
        tvPreview.setTextSize(currentSize);
        tvPreview.setText("The quick brown fox jumps. / Der schnelle Fuchs springt.");

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                float size = 12f + progress;
                tvPreview.setTextSize(size);
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        new AlertDialog.Builder(this)
                .setTitle("Font Size")
                .setView(dialogView)
                .setPositiveButton("Apply", (d, w) -> {
                    float newSize = 12f + seekBar.getProgress();
                    tvDocumentContent.setTextSize(newSize);
                    preferenceManager.setFontSize(newSize);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void toggleNightMode() {
        boolean newMode = !preferenceManager.isNightMode();
        preferenceManager.setNightMode(newMode);
        AppCompatDelegate.setDefaultNightMode(
                newMode ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    private void quickSaveWord(String word) {
        // Fetch and save without showing the bottom sheet
        DefinitionFetcher.fetch(word, isGerman, new DefinitionFetcher.DefinitionCallback() {
            @Override
            public void onSuccess(ParsedDefinition def) {
                executor.execute(() -> {
                    SavedWord saved = new SavedWord(
                            word, def.getDefinition(),
                            def.getPartOfSpeech(),
                            isGerman ? "de" : "en",
                            def.getSource()
                    );
                    savedWordDao.insert(saved);
                    runOnUiThread(() ->
                            Toast.makeText(DocumentReaderActivity.this,
                                    "💾 Saved: " + word, Toast.LENGTH_SHORT).show()
                    );
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                // Save word without definition
                executor.execute(() -> {
                    SavedWord saved = new SavedWord(
                            word, "", "", isGerman ? "de" : "en", ""
                    );
                    savedWordDao.insert(saved);
                    runOnUiThread(() ->
                            Toast.makeText(DocumentReaderActivity.this,
                                    "💾 Saved: " + word, Toast.LENGTH_SHORT).show()
                    );
                });
            }
        });
    }

    private void loadDocument(Uri uri) {
        new Thread(() -> {
            fullText = FileUtils.extractText(this, uri);
            runOnUiThread(() -> {
                if (fullText == null || fullText.isEmpty()) {
                    tvDocumentContent.setText("Could not read document.");
                } else {
                    tvDocumentContent.setText(fullText);
                }
            });
        }).start();
    }

    private void highlightWord(int start, int end) {
        if (tvDocumentContent.getText() == null) return;
        SpannableString spannable = new SpannableString(tvDocumentContent.getText());
        spannable.setSpan(new BackgroundColorSpan(0xFFFFEB3B),
                start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvDocumentContent.setText(spannable);
    }

    private void showDefinitionSheet(String word) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this)
                .inflate(R.layout.bottom_sheet_definition, null);
        dialog.setContentView(sheetView);

        TextView tvWord        = sheetView.findViewById(R.id.tvWord);
        TextView tvLangLabel   = sheetView.findViewById(R.id.tvLanguageLabel);
        TextView tvPos         = sheetView.findViewById(R.id.tvPartOfSpeech);
        TextView tvDef         = sheetView.findViewById(R.id.tvDefinition);
        TextView tvExample     = sheetView.findViewById(R.id.tvExample);
        TextView tvSource      = sheetView.findViewById(R.id.tvSource);
        ProgressBar progress   = sheetView.findViewById(R.id.progressBar);
        Button btnSave         = sheetView.findViewById(R.id.btnSave);
        Button btnSpeak        = sheetView.findViewById(R.id.btnSpeak);

        tvWord.setText(word);
        tvLangLabel.setText(isGerman ? "🇩🇪 German" : "🇬🇧 English");
        progress.setVisibility(View.VISIBLE);
        btnSave.setVisibility(View.GONE);
        btnSpeak.setVisibility(View.GONE);

        dialog.show();

        DefinitionFetcher.fetch(word, isGerman, new DefinitionFetcher.DefinitionCallback() {
            @Override
            public void onSuccess(ParsedDefinition definition) {
                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    tvPos.setText(definition.getPartOfSpeech());
                    tvDef.setText(definition.getDefinition());
                    tvDef.setVisibility(View.VISIBLE);

                    if (definition.getExample() != null
                            && !definition.getExample().isEmpty()) {
                        tvExample.setText("📝 " + definition.getExample());
                        tvExample.setVisibility(View.VISIBLE);
                    }

                    tvSource.setText("Source: " + definition.getSource());
                    tvSource.setVisibility(View.VISIBLE);

                    // Show action buttons
                    btnSave.setVisibility(View.VISIBLE);
                    btnSpeak.setVisibility(View.VISIBLE);

                    btnSpeak.setOnClickListener(v ->
                            ttsManager.speak(word, isGerman)
                    );

                    btnSave.setOnClickListener(v -> {
                        executor.execute(() -> {
                            SavedWord saved = new SavedWord(
                                    word,
                                    definition.getDefinition(),
                                    definition.getPartOfSpeech(),
                                    isGerman ? "de" : "en",
                                    definition.getSource()
                            );
                            savedWordDao.insert(saved);
                            runOnUiThread(() -> {
                                btnSave.setText("✅ Saved!");
                                btnSave.setEnabled(false);
                                Toast.makeText(DocumentReaderActivity.this,
                                        "Word saved to your list",
                                        Toast.LENGTH_SHORT).show();
                            });
                        });
                    });
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                runOnUiThread(() -> {
                    progress.setVisibility(View.GONE);
                    tvDef.setText(errorMessage);
                    tvDef.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    private void updateToggleButton() {
        btnToggleLanguage.setText(isGerman ? "🇩🇪 German" : "🇬🇧 English");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        ttsManager.shutdown();
        executor.shutdown();
    }
}