package ru.yandex.practicum.exceptions;

public class WordleGameException extends RuntimeException {
    public WordleGameException(String message) {
        super(message);
    }

    public WordleGameException(String message, Throwable cause) {
        super(message, cause);
    }
}