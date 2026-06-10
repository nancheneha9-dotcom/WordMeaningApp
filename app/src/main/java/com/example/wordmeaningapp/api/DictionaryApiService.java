package com.example.wordmeaningapp.api;

import com.example.wordmeaningapp.model.WordDefinition;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface DictionaryApiService {

    @GET("entries/en/{word}")
    Call<List<WordDefinition>> getEnglishDefinition(@Path("word") String word);
}