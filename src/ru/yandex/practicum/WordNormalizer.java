package ru.yandex.practicum;

public final class WordNormalizer {

    private WordNormalizer() {
    }

    public static String normalize(String word) {
        if (word == null) {
            return "";
        }
        return word.trim()
                .toLowerCase()
                .replace('ё', 'е');
    }
}