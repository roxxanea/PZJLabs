package ua.kpi.comsys.collections;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class WordCounter {

    private static final Pattern SEPARATOR = Pattern.compile("[^A-Za-z0-9]+");

    public Map<String, Integer> countWords(List<String> textLines) {
        if (textLines == null) {
            throw new IllegalArgumentException("textLines cannot be null");
        }

        Map<String, Integer> counts = new HashMap<>();
        for (String line : textLines) {
            if (line == null) {
                continue;
            }
            for (String word : SEPARATOR.split(line)) {
                if (!word.isEmpty()) {
                    counts.merge(word.toLowerCase(Locale.ROOT), 1, Integer::sum);
                }
            }
        }
        return counts;
    }

    public Set<String> getUniqueWords(List<String> textLines) {
        return new HashSet<>(countWords(textLines).keySet());
    }
}
