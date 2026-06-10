package com.example.wordmeaningapp.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FreeDictNewResponse {

    @SerializedName("word")
    private String word;

    @SerializedName("entries")
    private List<Entry> entries;

    @SerializedName("source")
    private Source source;

    public String getWord() { return word; }
    public List<Entry> getEntries() { return entries; }

    public static class Entry {
        @SerializedName("language")
        private Language language;

        @SerializedName("partOfSpeech")
        private String partOfSpeech;

        @SerializedName("senses")
        private List<Sense> senses;

        public Language getLanguage() { return language; }
        public String getPartOfSpeech() { return partOfSpeech; }
        public List<Sense> getSenses() { return senses; }
    }

    public static class Language {
        @SerializedName("code")
        private String code;

        @SerializedName("name")
        private String name;

        public String getCode() { return code; }
        public String getName() { return name; }
    }

    public static class Sense {
        @SerializedName("definition")
        private String definition;

        @SerializedName("examples")
        private List<String> examples;

        @SerializedName("synonyms")
        private List<String> synonyms;

        @SerializedName("translations")
        private List<Translation> translations;

        public String getDefinition() { return definition; }
        public List<String> getExamples() { return examples; }
        public List<String> getSynonyms() { return synonyms; }
        public List<Translation> getTranslations() { return translations; }

        public String getFirstExample() {
            if (examples != null && !examples.isEmpty()) return examples.get(0);
            return null;
        }
    }

    public static class Translation {
        @SerializedName("language")
        private Language language;

        @SerializedName("word")
        private String word;

        public Language getLanguage() { return language; }
        public String getWord() { return word; }
    }

    public static class Source {
        @SerializedName("url")
        private String url;

        public String getUrl() { return url; }
    }
}