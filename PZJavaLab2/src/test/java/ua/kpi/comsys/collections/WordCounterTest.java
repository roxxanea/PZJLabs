package ua.kpi.comsys.collections;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordCounterTest {

    private final WordCounter counter = new WordCounter();

    @Test
    void countsWordsIgnoringCase() {
        assertEquals(Map.of("java", 3, "is", 1),
                counter.countWords(List.of("Java is JAVA", "java")));
    }

    @Test
    void splitsByNonAlphanumericCharacters() {
        assertEquals(Map.of("hello", 1, "world", 1, "java21", 1),
                counter.countWords(List.of("  Hello, world!..  java21 ")));
    }

    @Test
    void ignoresNonLatinLetters() {
        assertEquals(Map.of("code", 1), counter.countWords(List.of("Привіт code")));
    }

    @Test
    void ignoresEmptyAndNullLines() {
        assertEquals(Map.of("a", 1), counter.countWords(Arrays.asList("", null, "!!!", "a")));
    }

    @Test
    void returnsEmptyResultsForEmptyList() {
        assertTrue(counter.countWords(List.of()).isEmpty());
        assertTrue(counter.getUniqueWords(List.of()).isEmpty());
    }

    @Test
    void returnsUniqueWords() {
        assertEquals(Set.of("one", "two"),
                counter.getUniqueWords(List.of("One two", "TWO one")));
    }

    @Test
    void countWordsRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> counter.countWords(null));
    }

    @Test
    void getUniqueWordsRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> counter.getUniqueWords(null));
    }
}
