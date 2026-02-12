package ru.yandex.practicum;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.exceptions.SystemException;
import ru.yandex.practicum.model.PlayerStat;
import ru.yandex.practicum.model.TopPlayersResponse;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

public class WordleServer {
    private static final int PORT = 8080;
    private static final String SUCCESS = "{\"status\":\"success\"}";
    private static final String ERROR = "{\"status\":\"error\",\"message\":\"%s\"}";

    private final WordleServerStatisticLoader statisticLoader;
    private final Gson gson;
    private HttpServer server;
    private final WordleLogger logger;

    public WordleServer(PrintWriter logger) {
        this.logger = new WordleLogger(logger, "WordleServer");
        this.statisticLoader = new WordleServerStatisticLoader(logger);
        this.gson = new Gson();
        this.logger.log("WordleServer инициализирован");
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/api/stats", new StatsHandler());
        server.createContext("/api/top", new TopHandler());

        server.setExecutor(null);
        server.start();

        logger.log("WordleServer запущен на порту " + PORT);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            logger.log("WordleServer остановлен");
        }
    }

    private class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String clientIp = exchange.getRemoteAddress().getAddress().getHostAddress();
            logger.log("POST запрос от " + clientIp);

            try {
                if (!"POST".equals(exchange.getRequestMethod())) {
                    sendResponse(exchange, 405, String.format(ERROR, "Метод не поддерживается"));
                    return;
                }

                String requestBody = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))
                        .lines()
                        .collect(Collectors.joining("\n"));

                logger.log("Тело запроса: " + requestBody);
                PlayerStat stat = gson.fromJson(requestBody, PlayerStat.class);

                if (stat.getNickname() == null || stat.getNickname().trim().isEmpty()) {
                    logger.log("Ошибка: никнейм обязателен");
                    sendResponse(exchange, 400, String.format(ERROR, "Никнейм обязателен"));
                    return;
                }

                statisticLoader.addStatistic(stat);
                logger.log("Статистика сохранена для игрока: " + stat.getNickname());
                sendResponse(exchange, 200, SUCCESS);

            } catch (JsonSyntaxException e) {
                logger.logError("Некорректный JSON", e);
                sendResponse(exchange, 400, String.format(ERROR, "Некорректный JSON"));
            } catch (SystemException e) {
                logger.logError("Ошибка сервера", e);
                sendResponse(exchange, 500, String.format(ERROR, "Ошибка сервера: " + e.getMessage()));
            }
        }
    }

    private class TopHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String clientIp = exchange.getRemoteAddress().getAddress().getHostAddress();
            logger.log("GET запрос от " + clientIp);

            try {
                if (!"GET".equals(exchange.getRequestMethod())) {
                    sendResponse(exchange, 405, String.format(ERROR, "Метод не поддерживается"));
                    return;
                }

                String query = exchange.getRequestURI().getQuery();
                String nickname = null;
                if (query != null && query.startsWith("nickname=")) {
                    nickname = query.substring(9);
                    logger.log("Запрошен топ для игрока: " + nickname);
                }

                List<PlayerStat> top10 = statisticLoader.getTopPlayers();
                PlayerStat currentPlayer = null;

                if (nickname != null && !nickname.isEmpty()) {
                    List<PlayerStat> playerStats = statisticLoader.getPlayerStats(nickname);
                    logger.log("Найдено побед у игрока " + nickname + ": " + playerStats.size());
                    if (!playerStats.isEmpty()) {
                        currentPlayer = playerStats.get(0);
                        currentPlayer.setAttempts(playerStats.size());
                    }
                }

                TopPlayersResponse response = new TopPlayersResponse(top10, currentPlayer);
                String jsonResponse = gson.toJson(response);
                logger.log("Отправлен ответ размером: " + jsonResponse.length() + " байт");

                sendResponse(exchange, 200, jsonResponse);

            } catch (SystemException e) {
                logger.logError("Ошибка сервера", e);
                sendResponse(exchange, 500, String.format(ERROR, "Ошибка сервера: " + e.getMessage()));
            }
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, response.getBytes(StandardCharsets.UTF_8).length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes(StandardCharsets.UTF_8));
        }
        logger.log("Ответ отправлен, код: " + statusCode);
    }

    public static void main(String[] args) {
        PrintWriter fileLogger = null;

        try {
            FileWriter fileWriter = new FileWriter("wordle_server.log",
                    StandardCharsets.UTF_8, true);
            BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);
            fileLogger = new PrintWriter(bufferedWriter);

            fileLogger.println("[" + new java.util.Date() + "] === WordleServer START ===");

            WordleServer server = new WordleServer(fileLogger);
            server.start();
            System.in.read();
            server.stop();

        } catch (IOException e) {
            System.err.println("Ошибка запуска сервера: " + e.getMessage());
            if (fileLogger != null) {
                fileLogger.println("[" + new java.util.Date() + "] Ошибка запуска: " + e.getMessage());
                e.printStackTrace(fileLogger);
            }
        } finally {
            if (fileLogger != null) {
                fileLogger.println("[" + new java.util.Date() + "] === WordleServer STOP ===");
                fileLogger.close();
            }
        }
    }
}
