package com.example.wordmeaningapp.utils;

import android.graphics.Color;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class SearchHighlighter {

    private final TextView textView;
    private List<Integer> matchPositions = new ArrayList<>();
    private int currentMatchIndex = -1;
    private String lastQuery = "";

    public SearchHighlighter(TextView textView) {
        this.textView = textView;
    }

    /**
     * Highlight all occurrences of query in the TextView.
     * Returns the number of matches found.
     */
    public int highlight(String query) {
        matchPositions.clear();
        currentMatchIndex = -1;
        lastQuery = query;

        if (query == null || query.isEmpty()) {
            textView.setText(textView.getText().toString());
            return 0;
        }

        String fullText = textView.getText().toString();
        String lowerText = fullText.toLowerCase();
        String lowerQuery = query.toLowerCase();

        SpannableString spannable = new SpannableString(fullText);

        int index = 0;
        while ((index = lowerText.indexOf(lowerQuery, index)) != -1) {
            matchPositions.add(index);
            spannable.setSpan(
                    new BackgroundColorSpan(0xFFFFEB3B), // yellow highlight
                    index, index + query.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );
            index += query.length();
        }

        textView.setText(spannable);

        if (!matchPositions.isEmpty()) {
            scrollToMatch(0);
        }

        return matchPositions.size();
    }

    /** Scroll to and highlight the next match in orange */
    public int nextMatch() {
        if (matchPositions.isEmpty()) return -1;
        currentMatchIndex = (currentMatchIndex + 1) % matchPositions.size();
        scrollToMatch(currentMatchIndex);
        return currentMatchIndex;
    }

    /** Scroll to and highlight the previous match */
    public int previousMatch() {
        if (matchPositions.isEmpty()) return -1;
        currentMatchIndex = (currentMatchIndex - 1 + matchPositions.size())
                % matchPositions.size();
        scrollToMatch(currentMatchIndex);
        return currentMatchIndex;
    }

    private void scrollToMatch(int index) {
        if (index < 0 || index >= matchPositions.size()) return;

        currentMatchIndex = index;
        String fullText = textView.getText().toString();
        SpannableString spannable = new SpannableString(fullText);

        // Yellow for all matches
        for (int pos : matchPositions) {
            spannable.setSpan(
                    new BackgroundColorSpan(0xFFFFEB3B),
                    pos, pos + lastQuery.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }

        // Orange for current match
        int currentPos = matchPositions.get(currentMatchIndex);
        spannable.setSpan(
                new BackgroundColorSpan(0xFFFF6F00),
                currentPos, currentPos + lastQuery.length(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        );
        spannable.setSpan(
                new ForegroundColorSpan(Color.WHITE),
                currentPos, currentPos + lastQuery.length(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        );

        textView.setText(spannable);

        // Scroll to position
        int line = textView.getLayout() != null
                ? textView.getLayout().getLineForOffset(currentPos) : 0;
        int y = textView.getLayout() != null
                ? textView.getLayout().getLineTop(line) : 0;

        if (textView.getParent() instanceof android.widget.ScrollView) {
            ((android.widget.ScrollView) textView.getParent()).smoothScrollTo(0, y);
        }
    }

    public void clear() {
        matchPositions.clear();
        currentMatchIndex = -1;
        lastQuery = "";
    }

    public int getMatchCount() { return matchPositions.size(); }
    public int getCurrentIndex() { return currentMatchIndex; }
}