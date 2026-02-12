package ru.yandex.practicum;

import java.io.PrintWriter;

public final class WordleLogger {

    private final PrintWriter logger;
    private final String componentName;

    public WordleLogger(PrintWriter logger, String componentName) {
        this.logger = logger;
        this.componentName = componentName;
    }

    public void log(String message) {
        if (logger != null) {
            logger.println("[" + componentName + "] " + message);
            logger.flush();
        }
    }

    public void logError(String message, Throwable e) {
        if (logger != null) {
            logger.println("[" + componentName + " ERROR] " + message + ": " + e.getMessage());
            e.printStackTrace(logger);
            logger.flush();
        }
    }
}
