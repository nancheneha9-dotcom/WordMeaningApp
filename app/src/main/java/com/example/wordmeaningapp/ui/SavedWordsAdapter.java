package com.example.wordmeaningapp.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.wordmeaningapp.R;
import com.example.wordmeaningapp.db.SavedWord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SavedWordsAdapter extends RecyclerView.Adapter<SavedWordsAdapter.WordViewHolder> {

    public interface OnWordActionListener {
        void onDelete(SavedWord word);
        void onFavoriteToggle(SavedWord word);
        void onWordClick(SavedWord word);
    }

    private List<SavedWord> words;
    private final OnWordActionListener listener;
    private static final SimpleDateFormat DATE_FMT =
            new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    public SavedWordsAdapter(List<SavedWord> words, OnWordActionListener listener) {
        this.words = words;
        this.listener = listener;
    }

    public void updateList(List<SavedWord> newWords) {
        this.words = newWords;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public WordViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_saved_word, parent, false);
        return new WordViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WordViewHolder holder, int position) {
        SavedWord word = words.get(position);
        holder.bind(word, listener);
    }

    @Override
    public int getItemCount() {
        return words != null ? words.size() : 0;
    }

    static class WordViewHolder extends RecyclerView.ViewHolder {

        TextView tvWord, tvPartOfSpeech, tvDefinition, tvDate, tvLanguage;
        ImageButton btnDelete, btnFavorite;

        WordViewHolder(View itemView) {
            super(itemView);
            tvWord        = itemView.findViewById(R.id.tvWord);
            tvPartOfSpeech = itemView.findViewById(R.id.tvPartOfSpeech);
            tvDefinition  = itemView.findViewById(R.id.tvDefinition);
            tvDate        = itemView.findViewById(R.id.tvDate);
            tvLanguage    = itemView.findViewById(R.id.tvLanguage);
            btnDelete     = itemView.findViewById(R.id.btnDelete);
            btnFavorite   = itemView.findViewById(R.id.btnFavorite);
        }

        void bind(SavedWord word, OnWordActionListener listener) {

            // Word
            tvWord.setText(word.word != null ? word.word : "");

            // Part of speech
            if (word.partOfSpeech != null && !word.partOfSpeech.isEmpty()) {
                tvPartOfSpeech.setText(word.partOfSpeech);
                tvPartOfSpeech.setVisibility(View.VISIBLE);
            } else {
                tvPartOfSpeech.setVisibility(View.GONE);
            }

            // Definition — truncate if too long
            if (word.definition != null && !word.definition.isEmpty()) {
                String def = word.definition.length() > 120
                        ? word.definition.substring(0, 120) + "…"
                        : word.definition;
                tvDefinition.setText(def);
                tvDefinition.setVisibility(View.VISIBLE);
            } else {
                tvDefinition.setText("No definition available");
                tvDefinition.setVisibility(View.VISIBLE);
            }

            // Date
            tvDate.setText(DATE_FMT.format(new Date(word.timestamp)));

            // Language flag
            tvLanguage.setText("de".equals(word.language) ? "🇩🇪" : "🇬🇧");

            // Favourite button icon
            btnFavorite.setImageResource(
                    word.isFavorite
                            ? android.R.drawable.btn_star_big_on
                            : android.R.drawable.btn_star_big_off
            );

            // Listeners
            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDelete(word);
            });

            btnFavorite.setOnClickListener(v -> {
                if (listener != null) listener.onFavoriteToggle(word);
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onWordClick(word);
            });
        }
    }
}