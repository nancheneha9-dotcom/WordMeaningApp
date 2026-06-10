package com.example.wordmeaningapp.utils;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wordmeaningapp.R;
import com.example.wordmeaningapp.db.AppDatabase;
import com.example.wordmeaningapp.db.SavedWord;
import com.example.wordmeaningapp.db.SavedWordDao;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SavedWordsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private SavedWordsAdapter adapter;
    private SavedWordDao dao;
    private LinearLayout emptyState;
    private TextView tvStats;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private String currentFilter = "all"; // "all", "de", "en", "favorites"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_words);

        setTitle("📚 My Word List");

        recyclerView = findViewById(R.id.recyclerView);
        emptyState   = findViewById(R.id.emptyState);
        tvStats      = findViewById(R.id.tvStats);
        TabLayout tabs = findViewById(R.id.tabs);

        dao = AppDatabase.getInstance(this).savedWordDao();

        adapter = new SavedWordsAdapter(new ArrayList<>(),
                new SavedWordsAdapter.OnWordActionListener() {
                    @Override
                    public void onDelete(SavedWord word) {
                        confirmDelete(word);
                    }

                    @Override
                    public void onFavoriteToggle(SavedWord word) {
                        word.isFavorite = !word.isFavorite;
                        executor.execute(() -> {
                            dao.update(word);
                            loadWords();
                        });
                    }

                    @Override
                    public void onWordClick(SavedWord word) {
                        showWordDetail(word);
                    }
                }
        );

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Tab filter
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: currentFilter = "all"; break;
                    case 1: currentFilter = "de"; break;
                    case 2: currentFilter = "en"; break;
                    case 3: currentFilter = "favorites"; break;
                }
                loadWords();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        loadWords();
    }

    private void loadWords() {
        executor.execute(() -> {
            List<SavedWord> words;
            switch (currentFilter) {
                case "de":        words = dao.getWordsByLanguage("de"); break;
                case "en":        words = dao.getWordsByLanguage("en"); break;
                case "favorites": words = dao.getFavorites(); break;
                default:          words = dao.getAllWords(); break;
            }
            int total = dao.getTotalCount();

            runOnUiThread(() -> {
                adapter.updateList(words);
                tvStats.setText("Total words saved: " + total);
                emptyState.setVisibility(words.isEmpty() ? View.VISIBLE : View.GONE);
                recyclerView.setVisibility(words.isEmpty() ? View.GONE : View.VISIBLE);
            });
        });
    }

    private void confirmDelete(SavedWord word) {
        new AlertDialog.Builder(this)
                .setTitle("Remove word?")
                .setMessage("Remove \"" + word.word + "\" from your list?")
                .setPositiveButton("Remove", (d, w) -> {
                    executor.execute(() -> {
                        dao.delete(word);
                        loadWords();
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showWordDetail(SavedWord word) {
        String msg = (word.definition != null ? word.definition : "")
                + (word.partOfSpeech != null && !word.partOfSpeech.isEmpty()
                ? "\n\nPart of speech: " + word.partOfSpeech : "");

        new AlertDialog.Builder(this)
                .setTitle(word.word)
                .setMessage(msg)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}