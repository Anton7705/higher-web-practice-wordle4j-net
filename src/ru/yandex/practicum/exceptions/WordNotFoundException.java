package ru.yandex.practicum.exceptions;

public class WordNotFoundException extends WordleGameException {
    public WordNotFoundException(String word) {
        super("Слово \"" + word + "\" отсутствует в словаре");
    }

    public WordNotFoundException(String word, Throwable cause) {
        super("Слово \"" + word + "\" отсутствует в словаре", cause);
    }
}
