package com.example.wordmeaningapp.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SavedWordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(SavedWord word);

    @Delete
    void delete(SavedWord word);

    @Update
    void update(SavedWord word);

    @Query("SELECT * FROM saved_words ORDER BY timestamp DESC")
    List<SavedWord> getAllWords();

    @Query("SELECT * FROM saved_words WHERE isFavorite = 1 ORDER BY timestamp DESC")
    List<SavedWord> getFavorites();

    @Query("SELECT * FROM saved_words WHERE language = :lang ORDER BY timestamp DESC")
    List<SavedWord> getWordsByLanguage(String lang);

    @Query("SELECT * FROM saved_words WHERE word = :word LIMIT 1")
    SavedWord findByWord(String word);

    @Query("DELETE FROM saved_words WHERE isFavorite = 0")
    void clearHistory();

    @Query("SELECT COUNT(*) FROM saved_words")
    int getTotalCount();
}