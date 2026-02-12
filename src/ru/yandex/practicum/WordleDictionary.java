package ru.yandex.practicum;

import java.util.List;
import ru.yandex.practicum.exceptions.WordleException;
import java.util.ArrayList;
import java.util.Random;

public class WordleDictionary {

    public static final int MAX_WORD_LENGTH = 5;
    private final Random random = new Random();

    private List<String> words;

    public WordleDictionary(List<String> words) {
        this.words = new ArrayList<>(words);
    }

    public String getRandomWord() {
        if (words.isEmpty()) {
            throw new WordleException("Словарь пуст!");
        }
        return words.get(random.nextInt(words.size()));
    }

    public List<String> getAllWords() {
        return new ArrayList<>(words);
    }

    public int size() {
        return words.size();
    }

    public boolean contains(String word) {
        if (word == null || word.trim().isEmpty()) {
            return false;
        }
        return words.contains(WordNormalizer.normalize(word));
    }
}