package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.InvalidWordLengthException;
import ru.yandex.practicum.exceptions.NoPossibleWordsException;
import ru.yandex.practicum.exceptions.WordNotFoundException;

import java.io.PrintWriter;
import java.util.*;

public class WordleGame {
    public static final int INIT_STEPS = 6;

    private final String answer;
    private int steps;
    private final WordleDictionary dictionary;
    private final WordleLogger logger;

    private Set<Character> knownLetters;
    private Set<Character> excludedLetters;
    private Map<Integer, Character> exactPositions;
    private Map<Integer, Set<Character>> wrongPositions;
    private Set<String> usedHints;

    public WordleGame(String answer, WordleDictionary dictionary, PrintWriter logger) {
        this.answer = answer;
        this.dictionary = dictionary;
        this.logger = new WordleLogger(logger, "WordleGame");
        this.steps = INIT_STEPS;

        this.knownLetters = new HashSet<>();
        this.excludedLetters = new HashSet<>();
        this.exactPositions = new HashMap<>();
        this.wrongPositions = new HashMap<>();
        this.usedHints = new HashSet<>();

        for (int i = 0; i < WordleDictionary.MAX_WORD_LENGTH; i++) {
            wrongPositions.put(i, new HashSet<>());
        }

        this.logger.log("Игра создана. Загадано слово: " + answer);
    }

    public String analyzeGuess(String guessRaw)
            throws InvalidWordLengthException, WordNotFoundException {

        String guess = WordNormalizer.normalize(guessRaw);
        logger.log("Анализ хода: '" + guessRaw + "' -> '" + guess + "'");

        if (guess.length() != WordleDictionary.MAX_WORD_LENGTH) {
            logger.log("Ошибка: неверная длина слова");
            throw new InvalidWordLengthException(guess);
        }

        if (!dictionary.contains(guess)) {
            logger.log("Ошибка: слово отсутствует в словаре");
            throw new WordNotFoundException(guess);
        }

        steps--;
        logger.log("Осталось попыток: " + steps);

        String mask = generateMask(guess, answer);
        logger.log("Маска: " + mask);

        updateLetterCollections(guess, mask);
        logger.log("Известные буквы: " + knownLetters);
        logger.log("Исключенные буквы: " + excludedLetters);

        return mask;
    }

    public String getHint()
            throws NoPossibleWordsException {

        logger.log("Запрос подсказки");
        List<String> possibleWords = findPossibleWords();
        logger.log("Найдено возможных слов: " + possibleWords.size());

        possibleWords.removeAll(usedHints);
        logger.log("После исключения использованных: " + possibleWords.size());

        if (possibleWords.isEmpty()) {
            logger.log("Ошибка: нет доступных подсказок");
            throw new NoPossibleWordsException("Нет новых слов, подходящих под текущие условия");
        }

        Random random = new Random();
        String hint = possibleWords.get(random.nextInt(possibleWords.size()));
        usedHints.add(hint);
        logger.log("Выдана подсказка: " + hint);

        return hint;
    }

    private List<String> findPossibleWords() {
        List<String> allWords = dictionary.getAllWords();
        List<String> possible = new ArrayList<>();

        for (String word : allWords) {
            if (isWordPossible(word)) {
                possible.add(word);
            }
        }

        return possible;
    }

    private boolean isWordPossible(String word) {
        for (char letter : knownLetters) {
            if (word.indexOf(letter) == -1) {
                return false;
            }
        }

        for (char letter : excludedLetters) {
            if (word.indexOf(letter) != -1) {
                return false;
            }
        }

        for (Map.Entry<Integer, Character> entry : exactPositions.entrySet()) {
            int position = entry.getKey();
            char requiredLetter = entry.getValue();
            if (word.charAt(position) != requiredLetter) {
                return false;
            }
        }

        for (Map.Entry<Integer, Set<Character>> entry : wrongPositions.entrySet()) {
            int position = entry.getKey();
            Set<Character> forbiddenLetters = entry.getValue();
            char letterAtPosition = word.charAt(position);

            if (forbiddenLetters.contains(letterAtPosition)) {
                return false;
            }

            for (char letter : knownLetters) {
                if (forbiddenLetters.contains(letter) && letterAtPosition == letter) {
                    return false;
                }
            }
        }

        return true;
    }

    private void updateLetterCollections(String guess, String mask) {
        for (int i = 0; i < WordleDictionary.MAX_WORD_LENGTH; i++) {
            char letter = guess.charAt(i);
            char mark = mask.charAt(i);

            switch (mark) {
                case '+':
                    knownLetters.add(letter);
                    exactPositions.put(i, letter);
                    excludedLetters.remove(letter);
                    break;

                case '^':
                    knownLetters.add(letter);
                    wrongPositions.get(i).add(letter);
                    excludedLetters.remove(letter);
                    break;

                case '-':
                    if (!knownLetters.contains(letter)) {
                        excludedLetters.add(letter);
                    }
                    break;
            }
        }
    }

    private String generateMask(String guess, String secret) {
        char[] mask = new char[WordleDictionary.MAX_WORD_LENGTH];
        Arrays.fill(mask, '-');

        Map<Character, Integer> secretLetterCount = new HashMap<>();
        for (char c : secret.toCharArray()) {
            secretLetterCount.put(c, secretLetterCount.getOrDefault(c, 0) + 1);
        }

        for (int i = 0; i < WordleDictionary.MAX_WORD_LENGTH; i++) {
            char g = guess.charAt(i);
            char s = secret.charAt(i);
            if (g == s) {
                mask[i] = '+';
                secretLetterCount.put(g, secretLetterCount.get(g) - 1);
            }
        }

        for (int i = 0; i < WordleDictionary.MAX_WORD_LENGTH; i++) {
            if (mask[i] == '+') continue;

            char g = guess.charAt(i);
            if (secretLetterCount.getOrDefault(g, 0) > 0) {
                mask[i] = '^';
                secretLetterCount.put(g, secretLetterCount.get(g) - 1);
            }
        }

        return new String(mask);
    }

    public int getStepsLeft() {
        return steps;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isWin(String lastMask) {
        return lastMask.equals("+++++");
    }

    public boolean isGameOver() {
        return steps <= 0;
    }
}
