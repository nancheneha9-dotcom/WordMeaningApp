package com.example.wordmeaningapp.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class RetrofitClient {

    // Old API — English only
    private static final String FREE_DICT_OLD_URL = "https://api.dictionaryapi.dev/api/v2/";

    // New API — supports English AND German, 8.5M+ words, no key needed
    private static final String FREE_DICT_NEW_URL = "https://freedictionaryapi.com/api/v1/";

    private static Retrofit freeDictOldRetrofit;
    private static Retrofit freeDictNewRetrofit;

    private static OkHttpClient buildClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BASIC);
        return new OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build();
    }

    // Old API — used as final fallback for English
    public static Retrofit getFreeDictOldInstance() {
        if (freeDictOldRetrofit == null) {
            freeDictOldRetrofit = new Retrofit.Builder()
                    .baseUrl(FREE_DICT_OLD_URL)
                    .client(buildClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return freeDictOldRetrofit;
    }

    // New API — primary for both English and German
    public static Retrofit getFreeDictNewInstance() {
        if (freeDictNewRetrofit == null) {
            freeDictNewRetrofit = new Retrofit.Builder()
                    .baseUrl(FREE_DICT_NEW_URL)
                    .client(buildClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return freeDictNewRetrofit;
    }
}