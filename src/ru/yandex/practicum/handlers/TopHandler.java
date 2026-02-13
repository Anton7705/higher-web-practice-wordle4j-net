package ru.yandex.practicum.handlers;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.WordleLogger;
import ru.yandex.practicum.WordleServerStatisticLoader;
import ru.yandex.practicum.exceptions.SystemException;
import ru.yandex.practicum.model.PlayerStat;
import ru.yandex.practicum.model.TopPlayersResponse;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class TopHandler extends BaseWordleHandler {
    private final WordleServerStatisticLoader statisticLoader;
    private final Gson gson;

    public TopHandler(WordleLogger logger, WordleServerStatisticLoader statisticLoader, Gson gson) {
        super(logger, "TopHandler");
        this.statisticLoader = statisticLoader;
        this.gson = gson;
    }

    @Override
    protected String getAllowedMethod() {
        return "GET";
    }

    @Override
    protected void handleInternal(HttpExchange exchange) throws IOException {
        try {
            String query = exchange.getRequestURI().getQuery();
            String nickname = extractNicknameFromQuery(query);

            if (nickname != null) {
                logger.log("Запрошен топ для игрока: " + nickname);
            }

            List<PlayerStat> top10 = statisticLoader.getTopPlayers();
            PlayerStat currentPlayer = getCurrentPlayerStats(nickname);

            TopPlayersResponse response = new TopPlayersResponse(top10, currentPlayer);
            String jsonResponse = gson.toJson(response);

            logger.log("Отправлен ответ размером: " + jsonResponse.length() + " байт");
            sendResponse(exchange, 200, jsonResponse);

        } catch (SystemException e) {
            logger.logError("Ошибка сервера", e);
            sendResponse(exchange, 500, String.format(ERROR, "Ошибка сервера: " + e.getMessage()));
        }
    }

    private String extractNicknameFromQuery(String query) {
        if (query != null && query.startsWith("nickname=")) {
            String encoded = query.substring(9);
            return URLDecoder.decode(encoded, StandardCharsets.UTF_8);
        }
        return null;
    }

    private PlayerStat getCurrentPlayerStats(String nickname) throws SystemException {
        if (nickname == null || nickname.isEmpty()) {
            return null;
        }

        List<PlayerStat> playerStats = statisticLoader.getPlayerStats(nickname);
        logger.log("Найдено побед у игрока " + nickname + ": " + playerStats.size());

        if (!playerStats.isEmpty()) {
            PlayerStat currentPlayer = playerStats.get(0);
            currentPlayer.setAttempts(playerStats.size());
            return currentPlayer;
        }

        return null;
    }
}
