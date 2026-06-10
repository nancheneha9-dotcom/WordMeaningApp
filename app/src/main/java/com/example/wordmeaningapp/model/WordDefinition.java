package com.example.wordmeaningapp.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class WordDefinition {

    @SerializedName("word")
    private String word;

    @SerializedName("meanings")
    private List<Meaning> meanings;

    public String getWord() { return word; }
    public List<Meaning> getMeanings() { return meanings; }

    public static class Meaning {
        @SerializedName("partOfSpeech")
        private String partOfSpeech;

        @SerializedName("definitions")
        private List<DefinitionEntry> definitions;

        public String getPartOfSpeech() { return partOfSpeech; }
        public List<DefinitionEntry> getDefinitions() { return definitions; }
    }

    public static class DefinitionEntry {
        @SerializedName("definition")
        private String definition;

        @SerializedName("example")
        private String example;

        public String getDefinition() { return definition; }
        public String getExample() { return example; }
    }
}