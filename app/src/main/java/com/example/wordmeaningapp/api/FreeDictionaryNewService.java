package com.example.wordmeaningapp.api;

import com.example.wordmeaningapp.model.FreeDictNewResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FreeDictionaryNewService {

    @GET("entries/{language}/{word}")
    Call<FreeDictNewResponse> getDefinition(
            @Path("language") String language,
            @Path("word") String word,
            @Query("translations") boolean includeTranslations
    );
}