package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import ru.yandex.practicum.model.PlayerStat;
import ru.yandex.practicum.exceptions.SystemException;

import java.io.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleServerStatisticLoaderTest {

    private WordleServerStatisticLoader loader;
    private PrintWriter testLogger;

    @BeforeEach
    void setUp() {
        testLogger = new PrintWriter(new StringWriter());
        loader = new WordleServerStatisticLoader(testLogger);
    }

    @Test
    @DisplayName("Сохранение и загрузка статистики")
    void testSaveAndLoad() throws SystemException {
        PlayerStat stat = new PlayerStat("test", 3, true);
        stat.setWord("герой");

        loader.addStatistic(stat);
        List<PlayerStat> loaded = loader.loadStatistics();

        assertFalse(loaded.isEmpty());
        assertEquals("test", loaded.get(0).getNickname());
        assertEquals(3, loaded.get(0).getAttempts());
        assertTrue(loaded.get(0).isUsedHint());
        assertEquals("герой", loaded.get(0).getWord());
    }
}
