package com.example.wordmeaningapp.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;
import okhttp3.ResponseBody;

public interface WiktionaryApiService {

    // English Wiktionary REST API (only EN supports /page/definition/)
    @GET("page/definition/{word}")
    retrofit2.Call<okhttp3.ResponseBody> getEnglishDefinition(
            @retrofit2.http.Path("word") String word
    );
}