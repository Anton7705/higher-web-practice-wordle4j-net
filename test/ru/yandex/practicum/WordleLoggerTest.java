package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.*;

class WordleLoggerTest {

    @Test
    @DisplayName("Логирование сообщений")
    void testLogging() {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        WordleLogger logger = new WordleLogger(printWriter, "TestComponent");

        logger.log("Тестовое сообщение");
        logger.logError("Ошибка", new RuntimeException("Тест"));

        printWriter.flush();
        String log = stringWriter.toString();

        assertTrue(log.contains("[TestComponent] Тестовое сообщение"));
        assertTrue(log.contains("[TestComponent ERROR] Ошибка: Тест"));
    }
}
