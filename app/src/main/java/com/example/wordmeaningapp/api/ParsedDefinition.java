package com.example.wordmeaningapp.model;

// A unified model to hold the result regardless of which API provided it
public class ParsedDefinition {

    private String word;
    private String partOfSpeech;
    private String definition;
    private String example;
    private String source; // "Wiktionary" or "Free Dictionary"

    public ParsedDefinition(String word, String partOfSpeech,
                            String definition, String example, String source) {
        this.word = word;
        this.partOfSpeech = partOfSpeech;
        this.definition = definition;
        this.example = example;
        this.source = source;
    }

    public String getWord() { return word; }
    public String getPartOfSpeech() { return partOfSpeech; }
    public String getDefinition() { return definition; }
    public String getExample() { return example; }
    public String getSource() { return source; }
}