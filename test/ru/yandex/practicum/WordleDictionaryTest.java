package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {

    private WordleDictionary dictionary;
    private List<String> wordList;

    @BeforeEach
    void setUp() {
        wordList = Arrays.asList("герой", "гонец", "молот", "радар", "слово", "ёлллл");
        dictionary = new WordleDictionary(wordList);
    }

    @Test
    @DisplayName("Проверка наличия слова в словаре")
    void testContains() {
        assertTrue(dictionary.contains("герой"));
        assertTrue(dictionary.contains("ГЕРОЙ"));
        assertTrue(dictionary.contains("  гёрой  "));
        assertTrue(dictionary.contains("  герой  "));
        assertFalse(dictionary.contains(""));
        assertFalse(dictionary.contains(null));
        assertFalse(dictionary.contains("йцуке"));
    }

    @Test
    @DisplayName("Получение случайного слова")
    void testGetRandomWord() {
        String word = dictionary.getRandomWord();
        assertTrue(wordList.contains(word));
    }

    @Test
    @DisplayName("Защитное копирование getAllWords")
    void testGetAllWords() {
        List<String> copy = dictionary.getAllWords();
        copy.clear();
        assertEquals(wordList.size(), dictionary.size());
    }
}