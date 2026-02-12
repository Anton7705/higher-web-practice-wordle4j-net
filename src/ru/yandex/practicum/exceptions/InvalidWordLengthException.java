package ru.yandex.practicum.exceptions;

// Неправильная длина слова (не 5 букв)
public class InvalidWordLengthException extends WordleGameException {
    public InvalidWordLengthException(String word) {
        super("Слово \"" + word + "\" должно быть из 5 букв");
    }

    public InvalidWordLengthException(String word, Throwable cause) {
        super("Слово \"" + word + "\" должно быть из 5 букв", cause);
    }
}
