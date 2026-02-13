package ru.yandex.practicum.handlers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.yandex.practicum.WordleLogger;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public abstract class BaseWordleHandler implements HttpHandler {
    protected static final String SUCCESS = "{\"status\":\"success\"}";
    protected static final String ERROR = "{\"status\":\"error\",\"message\":\"%s\"}";

    protected final WordleLogger logger;
    protected final String handlerName;

    public BaseWordleHandler(WordleLogger logger, String handlerName) {
        this.logger = logger;
        this.handlerName = handlerName;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();

        try {
            if (!getAllowedMethod().equals(method)) {
                sendResponse(exchange, 405, String.format(ERROR, "Метод не поддерживается"));
                return;
            }

            handleInternal(exchange);

        } catch (Exception e) {
            logger.logError("Ошибка обработки запроса", e);
            sendResponse(exchange, 500, String.format(ERROR, "Внутренняя ошибка сервера"));
        }
    }

    protected abstract void handleInternal(HttpExchange exchange) throws Exception;

    protected abstract String getAllowedMethod();

    protected void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, response.getBytes(StandardCharsets.UTF_8).length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes(StandardCharsets.UTF_8));
        }
        logger.log("Ответ отправлен, код: " + statusCode);
    }

    protected String readRequestBody(HttpExchange exchange) throws IOException {
        return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }
}
