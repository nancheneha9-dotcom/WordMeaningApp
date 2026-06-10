package com.example.wordmeaningapp.db;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "saved_words")
public class SavedWord {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String word;
    public String definition;
    public String partOfSpeech;
    public String language;   // "de" or "en"
    public String source;     // "Wiktionary", "MyMemory" etc.
    public long timestamp;    // System.currentTimeMillis()
    public boolean isFavorite;

    public SavedWord(String word, String definition, String partOfSpeech,
                     String language, String source) {
        this.word = word;
        this.definition = definition;
        this.partOfSpeech = partOfSpeech;
        this.language = language;
        this.source = source;
        this.timestamp = System.currentTimeMillis();
        this.isFavorite = false;
    }
}