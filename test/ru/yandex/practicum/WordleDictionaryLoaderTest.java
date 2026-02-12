package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import ru.yandex.practicum.exceptions.SystemException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Загрузка словаря из файла")
    void testLoadDictionary() throws Exception {
        Path dictFile = tempDir.resolve("test_dict.txt");
        try (PrintWriter writer = new PrintWriter(dictFile.toFile(), StandardCharsets.UTF_8)) {
            writer.println("герой");
            writer.println("гонец");
            writer.println("молот");
            writer.println("ёжик");
            writer.println("слишкомдлинное");
        }

        PrintWriter testLogger = new PrintWriter(new StringWriter());
        WordleDictionaryLoader loader = new WordleDictionaryLoader(testLogger);
        WordleDictionary dictionary = loader.loadDictionary(dictFile.toString());

        assertEquals(3, dictionary.size());
        assertTrue(dictionary.contains("герой"));
        assertFalse(dictionary.contains("ежик"));
        assertFalse(dictionary.contains("слишкомдлинное"));
    }

    @Test
    @DisplayName("Ошибка при пустом словаре")
    void testEmptyDictionary() {
        Path emptyFile = tempDir.resolve("empty.txt");

        PrintWriter testLogger = new PrintWriter(new StringWriter());
        WordleDictionaryLoader loader = new WordleDictionaryLoader(testLogger);

        assertThrows(SystemException.class, () -> loader.loadDictionary(emptyFile.toString()));
    }
}
