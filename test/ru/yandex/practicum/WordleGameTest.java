package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import ru.yandex.practicum.exceptions.*;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {

    private WordleDictionary dictionary;
    private WordleGame game;
    private String secretWord = "герой";
    private PrintWriter testLogger;

    @BeforeEach
    void setUp() {
        List<String> words = Arrays.asList("герой", "гонец", "молот", "радар", "слово", "колоб", "драма");
        dictionary = new WordleDictionary(words);
        testLogger = new PrintWriter(new StringWriter());
        game = new WordleGame(secretWord, dictionary, testLogger);
    }

    @Test
    @DisplayName("Правильный алгоритм маски Wordle")
    void testGenerateMask() {
        assertEquals("+++++", game.analyzeGuess("герой"));

        assertEquals("+^-^-", game.analyzeGuess("гонец"));

        WordleGame game2 = new WordleGame("молот", dictionary, testLogger);
        assertEquals("-+++-", game2.analyzeGuess("колоб"));

        WordleGame game3 = new WordleGame("радар", dictionary, testLogger);
        assertEquals("^^^-", game3.analyzeGuess("драма").substring(0, 4));
    }

    @Test
    @DisplayName("Проверка длины слова")
    void testInvalidLength() {
        assertThrows(InvalidWordLengthException.class, () -> game.analyzeGuess("слово1"));
        assertThrows(InvalidWordLengthException.class, () -> game.analyzeGuess("слов"));
        assertThrows(InvalidWordLengthException.class, () -> game.analyzeGuess(""));
    }

    @Test
    @DisplayName("Проверка наличия в словаре")
    void testWordNotFound() {
        assertThrows(WordNotFoundException.class, () -> game.analyzeGuess("абвгд"));
    }

    @Test
    @DisplayName("Уменьшение количества попыток")
    void testStepsDecrement() {
        assertEquals(6, game.getStepsLeft());
        game.analyzeGuess("гонец");
        assertEquals(5, game.getStepsLeft());
    }

    @Test
    @DisplayName("Проверка победы")
    void testWin() {
        assertFalse(game.isWin("-----"));
        assertFalse(game.isWin("+^-^-"));
        assertTrue(game.isWin("+++++"));
    }

    @Test
    @DisplayName("Проверка окончания игры")
    void testGameOver() {
        assertFalse(game.isGameOver());
        for (int i = 0; i < 6; i++) {
            if (!game.isGameOver()) {
                try {
                    game.analyzeGuess("гонец");
                } catch (Exception e) {
                }
            }
        }
        assertTrue(game.isGameOver());
    }

    @Test
    @DisplayName("Подсказки не повторяются")
    void testNoDuplicateHints() {
        List<String> smallDict = Arrays.asList("герой", "гонец");
        WordleDictionary smallDictionary = new WordleDictionary(smallDict);
        WordleGame smallGame = new WordleGame("герой", smallDictionary, testLogger);

        String hint1 = smallGame.getHint();
        String hint2 = smallGame.getHint();

        assertNotEquals(hint1, hint2);
    }
}
