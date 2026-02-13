package ru.yandex.practicum;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.handlers.StatsHandler;
import ru.yandex.practicum.handlers.TopHandler;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class WordleServer {
    private static final int PORT = 8080;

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

        server.createContext("/api/stats", new StatsHandler(logger, statisticLoader, gson));
        server.createContext("/api/top", new TopHandler(logger, statisticLoader, gson));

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
