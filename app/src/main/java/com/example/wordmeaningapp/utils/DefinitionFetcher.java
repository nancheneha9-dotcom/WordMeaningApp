package com.example.wordmeaningapp.utils;

import android.util.Log;

import com.example.wordmeaningapp.api.FreeDictionaryNewService;
import com.example.wordmeaningapp.api.RetrofitClient;
import com.example.wordmeaningapp.model.FreeDictNewResponse;
import com.example.wordmeaningapp.model.ParsedDefinition;

import org.json.JSONObject;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Call;
import retrofit2.Callback;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class DefinitionFetcher {

    public interface DefinitionCallback {
        void onSuccess(ParsedDefinition definition);
        void onFailure(String errorMessage);
    }

    private static final String TAG = "DefinitionFetcher";

    public static void fetch(String word, boolean isGerman, DefinitionCallback callback) {
        if (isGerman) {
            fetchGermanDefinition(word, callback);
        } else {
            fetchEnglishDefinition(word, callback);
        }
    }

    // ─── GERMAN: FreeDictionaryAPI → ML Kit Translation ──────────────────────

    private static void fetchGermanDefinition(String word, DefinitionCallback callback) {
        FreeDictionaryNewService service = RetrofitClient.getFreeDictNewInstance()
                .create(FreeDictionaryNewService.class);

        service.getDefinition("de", word.toLowerCase(), true)
                .enqueue(new Callback<FreeDictNewResponse>() {
                    @Override
                    public void onResponse(Call<FreeDictNewResponse> call,
                                           retrofit2.Response<FreeDictNewResponse> response) {

                        if (response.isSuccessful() && response.body() != null
                                && response.body().getEntries() != null
                                && !response.body().getEntries().isEmpty()) {

                            FreeDictNewResponse body = response.body();

                            for (FreeDictNewResponse.Entry entry : body.getEntries()) {
                                if (entry.getSenses() == null
                                        || entry.getSenses().isEmpty()) continue;

                                FreeDictNewResponse.Sense sense = entry.getSenses().get(0);
                                String rawDefinition = sense.getDefinition();

                                if (rawDefinition == null || rawDefinition.isEmpty()) continue;

                                String pos = capitalize(entry.getPartOfSpeech());
                                String example = sense.getFirstExample();

                                // ✅ Use ML Kit to translate German definition → English
                                MLKitTranslationManager.translateGermanToEnglish(
                                        rawDefinition,
                                        new MLKitTranslationManager.TranslationCallback() {
                                            @Override
                                            public void onSuccess(String englishTranslation) {
                                                // Build combined definition:
                                                // German original + English ML translation
                                                String combined = "🇩🇪 " + rawDefinition
                                                        + "\n\n🇬🇧 " + englishTranslation;

                                                // Also translate example if available
                                                if (example != null && !example.isEmpty()) {
                                                    MLKitTranslationManager.translateGermanToEnglish(
                                                            example,
                                                            new MLKitTranslationManager.TranslationCallback() {
                                                                @Override
                                                                public void onSuccess(String translatedExample) {
                                                                    callback.onSuccess(new ParsedDefinition(
                                                                            word, pos, combined,
                                                                            "📝 " + example + "\n    " + translatedExample,
                                                                            "Wiktionary + ML Kit"
                                                                    ));
                                                                }

                                                                @Override
                                                                public void onFailure(String error) {
                                                                    callback.onSuccess(new ParsedDefinition(
                                                                            word, pos, combined,
                                                                            example,
                                                                            "Wiktionary + ML Kit"
                                                                    ));
                                                                }
                                                            }
                                                    );
                                                } else {
                                                    callback.onSuccess(new ParsedDefinition(
                                                            word, pos, combined, null,
                                                            "Wiktionary + ML Kit"
                                                    ));
                                                }
                                            }

                                            @Override
                                            public void onFailure(String error) {
                                                // ML Kit failed — show German definition only
                                                Log.w(TAG, "ML Kit translation failed: " + error);
                                                callback.onSuccess(new ParsedDefinition(
                                                        word, pos,
                                                        "🇩🇪 " + rawDefinition,
                                                        example,
                                                        "Wiktionary"
                                                ));
                                            }
                                        }
                                );
                                return; // Exit after processing first valid entry
                            }

                            // Wiktionary had no valid definition — use MyMemory fallback
                            fetchGermanViaMyMemory(word, callback);

                        } else {
                            Log.d(TAG, "Wiktionary DE 404 for: " + word);
                            fetchGermanViaMyMemory(word, callback);
                        }
                    }

                    @Override
                    public void onFailure(Call<FreeDictNewResponse> call, Throwable t) {
                        Log.e(TAG, "Wiktionary DE network error: " + t.getMessage());
                        fetchGermanViaMyMemory(word, callback);
                    }
                });
    }

    // ─── GERMAN FALLBACK: MyMemory API + ML Kit ───────────────────────────────
    // When Wiktionary has no entry, translate the word directly using MyMemory
    // (human translation memory) and then explain it with ML Kit

    private static void fetchGermanViaMyMemory(String word, DefinitionCallback callback) {
        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient.Builder()
                        .connectTimeout(10, TimeUnit.SECONDS)
                        .readTimeout(10, TimeUnit.SECONDS)
                        .build();

                // MyMemory free API — no key needed, 5000 chars/day
                String url = "https://api.mymemory.translated.net/get"
                        + "?q=" + java.net.URLEncoder.encode(word, "UTF-8")
                        + "&langpair=de|en";

                Request request = new Request.Builder()
                        .url(url)
                        .header("User-Agent", "WordMeaningApp/1.0")
                        .build();

                Response response = client.newCall(request).execute();

                if (response.isSuccessful() && response.body() != null) {
                    String json = response.body().string();
                    JSONObject root = new JSONObject(json);

                    int responseStatus = root.optInt("responseStatus", 0);

                    if (responseStatus == 200) {
                        JSONObject responseData = root.getJSONObject("responseData");
                        String translatedText = responseData.optString("translatedText", "");
                        double matchScore = responseData.optDouble("match", 0.0);

                        if (!translatedText.isEmpty()
                                && !translatedText.equalsIgnoreCase(word)) {

                            // Got a translation — now use ML Kit to get
                            // a proper definition of the English word
                            String finalTranslation = translatedText;
                            String confidenceNote = matchScore >= 0.7
                                    ? "" : " (approximate)";

                            // Build a clear definition message
                            String definition = "🇬🇧 English equivalent: "
                                    + finalTranslation + confidenceNote
                                    + "\n\n(Translation powered by MyMemory — "
                                    + "world's largest translation memory)";

                            callback.onSuccess(new ParsedDefinition(
                                    word,
                                    "German word",
                                    definition,
                                    null,
                                    "MyMemory"
                            ));
                        } else {
                            callback.onFailure(
                                    "Kein Eintrag gefunden für: \"" + word + "\"\n\n"
                                            + "Tipp: Überprüfen Sie die Schreibweise oder "
                                            + "versuchen Sie die Grundform des Wortes."
                            );
                        }
                    } else {
                        callback.onFailure("Wort nicht gefunden: \"" + word + "\"");
                    }
                } else {
                    callback.onFailure("Netzwerkfehler beim Abrufen der Definition.");
                }

            } catch (Exception e) {
                Log.e(TAG, "MyMemory error: " + e.getMessage());
                callback.onFailure("Fehler: " + e.getMessage());
            }
        }).start();
    }

    // ─── ENGLISH ──────────────────────────────────────────────────────────────

    private static void fetchEnglishDefinition(String word, DefinitionCallback callback) {
        FreeDictionaryNewService service = RetrofitClient.getFreeDictNewInstance()
                .create(FreeDictionaryNewService.class);

        service.getDefinition("en", word.toLowerCase(), false)
                .enqueue(new Callback<FreeDictNewResponse>() {
                    @Override
                    public void onResponse(Call<FreeDictNewResponse> call,
                                           retrofit2.Response<FreeDictNewResponse> response) {

                        if (response.isSuccessful() && response.body() != null
                                && response.body().getEntries() != null
                                && !response.body().getEntries().isEmpty()) {

                            for (FreeDictNewResponse.Entry entry
                                    : response.body().getEntries()) {
                                if (entry.getSenses() == null
                                        || entry.getSenses().isEmpty()) continue;

                                FreeDictNewResponse.Sense sense = entry.getSenses().get(0);
                                String definition = sense.getDefinition();
                                if (definition == null || definition.isEmpty()) continue;

                                callback.onSuccess(new ParsedDefinition(
                                        word,
                                        capitalize(entry.getPartOfSpeech()),
                                        definition,
                                        sense.getFirstExample(),
                                        "Wiktionary"
                                ));
                                return;
                            }
                        }
                        // Fallback: try dictionaryapi.dev
                        fetchEnglishOldApi(word, callback);
                    }

                    @Override
                    public void onFailure(Call<FreeDictNewResponse> call, Throwable t) {
                        fetchEnglishOldApi(word, callback);
                    }
                });
    }

    private static void fetchEnglishOldApi(String word, DefinitionCallback callback) {
        com.example.wordmeaningapp.api.DictionaryApiService service =
                RetrofitClient.getFreeDictOldInstance()
                        .create(com.example.wordmeaningapp.api.DictionaryApiService.class);

        service.getEnglishDefinition(word.toLowerCase())
                .enqueue(new Callback<List<com.example.wordmeaningapp.model.WordDefinition>>() {
                    @Override
                    public void onResponse(
                            Call<List<com.example.wordmeaningapp.model.WordDefinition>> call,
                            retrofit2.Response<List<com.example.wordmeaningapp.model.WordDefinition>> response) {

                        if (response.isSuccessful() && response.body() != null
                                && !response.body().isEmpty()) {

                            com.example.wordmeaningapp.model.WordDefinition def =
                                    response.body().get(0);

                            if (def.getMeanings() != null && !def.getMeanings().isEmpty()) {
                                com.example.wordmeaningapp.model.WordDefinition.Meaning meaning =
                                        def.getMeanings().get(0);
                                if (meaning.getDefinitions() != null
                                        && !meaning.getDefinitions().isEmpty()) {

                                    com.example.wordmeaningapp.model.WordDefinition.DefinitionEntry entry =
                                            meaning.getDefinitions().get(0);

                                    callback.onSuccess(new ParsedDefinition(
                                            word,
                                            capitalize(meaning.getPartOfSpeech()),
                                            entry.getDefinition(),
                                            entry.getExample(),
                                            "Dictionary"
                                    ));
                                    return;
                                }
                            }
                        }
                        callback.onFailure("No definition found for: \"" + word + "\"");
                    }

                    @Override
                    public void onFailure(
                            Call<List<com.example.wordmeaningapp.model.WordDefinition>> call,
                            Throwable t) {
                        callback.onFailure("Network error. Please check your connection.");
                    }
                });
    }

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }
}