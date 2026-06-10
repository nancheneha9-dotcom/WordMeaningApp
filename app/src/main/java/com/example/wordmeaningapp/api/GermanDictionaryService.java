package com.example.wordmeaningapp.api;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface GermanDictionaryService {

    // MediaWiki Action API — works on de.wiktionary.org
    // Returns the parsed wikitext extract for a German word
    @GET("api.php?action=query&prop=extracts&exintro=true&explaintext=true&redirects=1&format=json")
    Call<ResponseBody> getGermanWord(@Query("titles") String word);
}