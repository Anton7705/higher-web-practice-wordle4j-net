package ru.yandex.practicum;


import ru.yandex.practicum.exceptions.SystemException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WordleDictionaryLoader {

    private final WordleLogger logger;

    public WordleDictionaryLoader(PrintWriter logger) {
        this.logger = new WordleLogger(logger, "DictionaryLoader");
    }

    public WordleDictionary loadDictionary(String fileName) throws SystemException {
        List<String> words = new ArrayList<>();

        logger.log("Загрузка словаря из файла: " + fileName);

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(fileName),
                        StandardCharsets.UTF_8))) {

            String line;
            while ((line = reader.readLine()) != null) {
                String word = WordNormalizer.normalize(line);

                if (word.length() == WordleDictionary.MAX_WORD_LENGTH) {
                    words.add(word);
                }
            }

            logger.log("Прочитано строк: " + words.size());

        } catch (IOException e) {
            logger.logError("Ошибка загрузки словаря: " + fileName, e);
            throw new SystemException("Ошибка загрузки словаря: " + fileName, e);
        }

        if (words.isEmpty()) {
            String errorMsg = "Словарь не содержит слов длины " + WordleDictionary.MAX_WORD_LENGTH;
            logger.log(errorMsg);
            throw new SystemException(errorMsg);
        }

        logger.log("Словарь загружен. Количество слов: " + words.size());
        return new WordleDictionary(words);
    }
}
