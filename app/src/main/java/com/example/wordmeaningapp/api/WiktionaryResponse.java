package com.example.wordmeaningapp.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.Map;

public class WiktionaryResponse {

    // Wiktionary REST API returns: { "de": [...] } or { "en": [...] }
    @SerializedName("de")
    private List<Entry> deEntries;

    @SerializedName("en")
    private List<Entry> enEntries;

    public List<Entry> getDeEntries() { return deEntries; }
    public List<Entry> getEnEntries() { return enEntries; }

    public static class Entry {
        @SerializedName("partOfSpeech")
        private String partOfSpeech;

        @SerializedName("language")
        private String language;

        @SerializedName("definitions")
        private List<Definition> definitions;

        public String getPartOfSpeech() { return partOfSpeech; }
        public String getLanguage() { return language; }
        public List<Definition> getDefinitions() { return definitions; }
    }

    public static class Definition {
        @SerializedName("definition")
        private String definition;

        @SerializedName("parsedExamples")
        private List<ParsedExample> parsedExamples;

        @SerializedName("examples")
        private List<String> examples;

        public String getDefinition() { return definition; }

        public String getFirstExample() {
            if (parsedExamples != null && !parsedExamples.isEmpty()) {
                return parsedExamples.get(0).getExample();
            }
            if (examples != null && !examples.isEmpty()) {
                return examples.get(0);
            }
            return null;
        }
    }

    public static class ParsedExample {
        @SerializedName("example")
        private String example;

        public String getExample() { return example; }
    }
}