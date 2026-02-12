package ru.yandex.practicum;

import ru.yandex.practicum.exceptions.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import com.google.gson.Gson;
import ru.yandex.practicum.model.PlayerStat;
import ru.yandex.practicum.model.TopPlayersResponse;

import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class Wordle {
    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "wordle.log";
    private static final String SERVER_URL = "http://localhost:8080/api";

    private PrintWriter logger;
    private WordleDictionary dictionary;
    private Scanner scanner;
    private List<String> guessesHistory;
    private final Gson gson;

    public Wordle() {
        this.gson = new Gson();
    }

    public static void main(String[] args) {
        Wordle game = new Wordle();
        game.run();
    }

    public void run() {
        try {
            initLogger();
            loadDictionary();
            playGame();
        } catch (SystemException e) {
            logError("Системная ошибка: " + e.getMessage(), e);
            System.out.println("Критическая ошибка: " + e.getMessage());
        } catch (Exception e) {
            logError("Неизвестная ошибка", e);
            System.out.println("Произошла неизвестная ошибка");
        } finally {
            closeResources();
        }
    }

    private void initLogger() throws SystemException {
        try {
            FileWriter fileWriter = new FileWriter(LOG_FILE, StandardCharsets.UTF_8, true);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
            this.logger = new PrintWriter(bufferedWriter);
            log("Лог-файл инициализирован");
        } catch (IOException e) {
            throw new SystemException("Не удалось создать лог-файл", e);
        }
    }

    private void loadDictionary() throws SystemException {
        log("Загрузка словаря из файла: " + DICTIONARY_FILE);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(logger);
        this.dictionary = loader.loadDictionary(DICTIONARY_FILE);
        log("Словарь загружен. Количество слов: " + dictionary.size());
    }

    private void playGame() {
        this.scanner = new Scanner(System.in);
        this.guessesHistory = new ArrayList<>();

        String secretWord = dictionary.getRandomWord();
        log("Загадано слово: " + secretWord);

        WordleGame game = new WordleGame(secretWord, dictionary, logger);
        boolean usedHint = false;

        System.out.println("Игра в слова! Угадайте слово из 5 букв.");
        System.out.println("У вас " + WordleGame.INIT_STEPS + " попыток.");
        System.out.println("Введите слово или нажмите Enter для подсказки:");

        while (!game.isGameOver()) {
            System.out.print("> ");
            String input = scanner.nextLine();

            try {
                if (input.trim().isEmpty()) {
                    String hint = game.getHint();
                    usedHint = true;
                    System.out.println("Подсказка: " + hint);
                    log("Выдана подсказка: " + hint);
                    continue;
                }

                String mask = game.analyzeGuess(input);
                guessesHistory.add(input);
                System.out.println("  " + mask);

                if (game.isWin(mask)) {
                    System.out.println("\nПоздравляем! Вы угадали слово \"" + secretWord + "\"!");
                    int attemptsUsed = WordleGame.INIT_STEPS - game.getStepsLeft();
                    System.out.println("Количество попыток: " + attemptsUsed);
                    log("Игрок победил. Слово: " + secretWord + ", попыток: " + attemptsUsed);

                    sendStatisticsToServer(game, secretWord, usedHint);
                    return;
                }

                if (!game.isGameOver()) {
                    System.out.println("Осталось попыток: " + game.getStepsLeft());
                }

            } catch (InvalidWordLengthException | WordNotFoundException e) {
                System.out.println("Ошибка: " + e.getMessage());
                log("Ошибка ввода: " + e.getMessage());
            } catch (NoPossibleWordsException e) {
                System.out.println("Не могу найти подсказку. Попробуйте другое слово.");
                log("Ошибка подсказки: " + e.getMessage());
            }
        }

        System.out.println("\nК сожалению, вы проиграли. Загаданное слово: \"" + secretWord + "\"");
        log("Игрок проиграл. Слово: " + secretWord);
    }

    private void sendStatisticsToServer(WordleGame game, String secretWord, boolean usedHint) {
        try {
            System.out.print("\nВведите ваш никнейм: ");
            String nickname = scanner.nextLine().trim();
            if (nickname.isEmpty()) {
                nickname = "Аноним";
            }

            int attemptsUsed = WordleGame.INIT_STEPS - game.getStepsLeft();
            PlayerStat stat = new PlayerStat(nickname, attemptsUsed, usedHint);
            stat.setWord(secretWord);

            String json = gson.toJson(stat);
            String postResponse = sendPostRequest(SERVER_URL + "/stats", json);
            log("Статистика отправлена на сервер. Ответ: " + postResponse);
            System.out.println("Статистика отправлена на сервер!");

            String topResponse = sendGetRequest(SERVER_URL + "/top?nickname="
                    + URLEncoder.encode(nickname, StandardCharsets.UTF_8));

            showTopPlayers(topResponse);

        } catch (IOException e) {
            logError("Ошибка отправки статистики на сервер", e);
            System.out.println("Убедитесь, что WordleServer запущен на порту 8080.");
        }
    }

    private String sendPostRequest(String urlString, String json) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setRequestProperty("Accept", "application/json");
        conn.setDoOutput(true);
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
            os.flush();
        }

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new IOException("Сервер вернул код: " + responseCode);
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            return br.lines().reduce("", (acc, line) -> acc + line);
        }
    }

    private String sendGetRequest(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new IOException("Сервер вернул код: " + responseCode);
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            return br.lines().reduce("", (acc, line) -> acc + line);
        }
    }

    private void showTopPlayers(String jsonResponse) {
        try {
            TopPlayersResponse response = gson.fromJson(jsonResponse, TopPlayersResponse.class);

            StringBuilder sb = new StringBuilder();
            sb.append("\n=== ТОП-10 ИГРОКОВ ===\n");

            if (response.getTop10() == null || response.getTop10().isEmpty()) {
                sb.append("Пока нет статистики\n");
            } else {
                int i = 1;
                for (PlayerStat stat : response.getTop10()) {
                    sb.append(String.format("%d. %s — %d побед%n",
                            i++,
                            stat.getNickname(),
                            stat.getAttempts()));
                }
            }

            if (response.getCurrentPlayer() != null) {
                sb.append("\nВаши победы: ").append(response.getCurrentPlayer().getAttempts()).append("\n");
            }

            sb.append("====================\n");

            System.out.println(sb);

        } catch (Exception e) {
            logError("Ошибка парсинга ответа сервера", e);
            System.out.println("Не удалось загрузить топ игроков");
        }
    }

    private void log(String message) {
        if (logger != null) {
            logger.println("[" + new Date() + "] " + message);
            logger.flush();
        }
    }

    private void logError(String message, Throwable e) {
        log(message + ": " + e.getMessage());
        e.printStackTrace(logger);
        logger.flush();
    }

    private void closeResources() {
        if (scanner != null) scanner.close();
        if (logger != null) {
            log("Завершение работы программы");
            logger.close();
        }
    }
}