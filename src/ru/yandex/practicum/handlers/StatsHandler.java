package ru.yandex.practicum.handlers;

import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.WordleLogger;
import ru.yandex.practicum.WordleServerStatisticLoader;
import ru.yandex.practicum.exceptions.SystemException;
import ru.yandex.practicum.model.PlayerStat;

import java.io.IOException;

public class StatsHandler extends BaseWordleHandler {
    private final WordleServerStatisticLoader statisticLoader;
    private final Gson gson;

    public StatsHandler(WordleLogger logger, WordleServerStatisticLoader statisticLoader, Gson gson) {
        super(logger, "StatsHandler");
        this.statisticLoader = statisticLoader;
        this.gson = gson;
    }

    @Override
    protected String getAllowedMethod() {
        return "POST";
    }

    @Override
    protected void handleInternal(HttpExchange exchange) throws IOException {
        try {
            String requestBody = readRequestBody(exchange);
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
