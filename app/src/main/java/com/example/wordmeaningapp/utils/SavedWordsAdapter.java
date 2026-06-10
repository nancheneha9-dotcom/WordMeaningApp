package com.example.wordmeaningapp.utils;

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
    public int getItemCount() { return words != null ? words.size() : 0; }

    static class WordViewHolder extends RecyclerView.ViewHolder {
        TextView tvWord, tvPos, tvDefinition, tvDate, tvLang;
        ImageButton btnDelete, btnFavorite;

        WordViewHolder(View itemView) {
            super(itemView);
            tvWord       = itemView.findViewById(R.id.tvWord);
            tvPos        = itemView.findViewById(R.id.tvPartOfSpeech);
            tvDefinition = itemView.findViewById(R.id.tvDefinition);
            tvDate       = itemView.findViewById(R.id.tvDate);
            tvLang       = itemView.findViewById(R.id.tvLanguage);
            btnDelete    = itemView.findViewById(R.id.btnDelete);
            btnFavorite  = itemView.findViewById(R.id.btnFavorite);
        }

        void bind(SavedWord word, OnWordActionListener listener) {
            tvWord.setText(word.word);
            tvPos.setText(word.partOfSpeech);

            // Truncate long definitions
            String def = word.definition;
            if (def != null && def.length() > 120) {
                def = def.substring(0, 120) + "…";
            }
            tvDefinition.setText(def);
            tvDate.setText(DATE_FMT.format(new Date(word.timestamp)));
            tvLang.setText("de".equals(word.language) ? "🇩🇪" : "🇬🇧");

            btnFavorite.setImageResource(word.isFavorite
                    ? android.R.drawable.btn_star_big_on
                    : android.R.drawable.btn_star_big_off);

            btnDelete.setOnClickListener(v -> listener.onDelete(word));
            btnFavorite.setOnClickListener(v -> listener.onFavoriteToggle(word));
            itemView.setOnClickListener(v -> listener.onWordClick(word));
        }
    }
}