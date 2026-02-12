package ru.yandex.practicum.exceptions;

public class NoPossibleWordsException extends WordleGameException {
    public NoPossibleWordsException(String message) {
        super(message);
    }

    public NoPossibleWordsException(String message, Throwable cause) {
        super(message, cause);
    }
}
