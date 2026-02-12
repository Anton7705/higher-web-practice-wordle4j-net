package ru.yandex.practicum;

import com.google.gson.*;
import ru.yandex.practicum.exceptions.SystemException;
import ru.yandex.practicum.model.PlayerStat;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class WordleServerStatisticLoader {
    private static final String STATS_FILE = "server_statistics.json";
    private final Gson gson;
    private final WordleLogger logger;

    public WordleServerStatisticLoader(PrintWriter logger) {
        this.logger = new WordleLogger(logger, "StatisticLoader");
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
        this.logger.log("Инициализация загрузчика статистики");
    }

    public void saveStatistics(List<PlayerStat> statistics) throws SystemException {
        logger.log("Сохранение статистики. Записей: " + statistics.size());

        try (Writer writer = new OutputStreamWriter(
                new FileOutputStream(STATS_FILE), StandardCharsets.UTF_8)) {
            gson.toJson(statistics, writer);
            logger.log("Статистика успешно сохранена");
        } catch (IOException e) {
            logger.logError("Ошибка сохранения статистики", e);
            throw new SystemException("Ошибка сохранения статистики", e);
        }
    }

    public List<PlayerStat> loadStatistics() throws SystemException {
        logger.log("Загрузка статистики из файла: " + STATS_FILE);
        File file = new File(STATS_FILE);

        if (!file.exists()) {
            logger.log("Файл статистики не найден, возвращаем пустой список");
            return new ArrayList<>();
        }

        try (Reader reader = new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8)) {
            PlayerStat[] stats = gson.fromJson(reader, PlayerStat[].class);
            int count = stats != null ? stats.length : 0;
            logger.log("Загружено записей: " + count);
            return stats != null ? new ArrayList<>(Arrays.asList(stats)) : new ArrayList<>();
        } catch (IOException e) {
            logger.logError("Ошибка загрузки статистики", e);
            throw new SystemException("Ошибка загрузки статистики", e);
        }
    }

    public void addStatistic(PlayerStat stat) throws SystemException {
        logger.log("Добавление статистики для игрока: " + stat.getNickname());
        List<PlayerStat> stats = loadStatistics();
        stats.add(stat);
        saveStatistics(stats);
        logger.log("Статистика добавлена");
    }

    public List<PlayerStat> getTopPlayers() throws SystemException {
        logger.log("Получение топа игроков");
        List<PlayerStat> allStats = loadStatistics();

        Map<String, Integer> winsCount = new LinkedHashMap<>();
        for (PlayerStat stat : allStats) {
            winsCount.put(stat.getNickname(),
                    winsCount.getOrDefault(stat.getNickname(), 0) + 1);
        }

        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(winsCount.entrySet());
        sorted.sort((e1, e2) -> e2.getValue().compareTo(e1.getValue()));

        List<PlayerStat> top10 = new ArrayList<>();
        for (int i = 0; i < Math.min(10, sorted.size()); i++) {
            String nickname = sorted.get(i).getKey();
            for (int j = allStats.size() - 1; j >= 0; j--) {
                PlayerStat stat = allStats.get(j);
                if (stat.getNickname().equals(nickname)) {
                    PlayerStat copy = new PlayerStat(
                            stat.getNickname(),
                            sorted.get(i).getValue(),
                            stat.isUsedHint()
                    );
                    copy.setWord(stat.getWord());
                    copy.setDate(stat.getDate());
                    top10.add(copy);
                    break;
                }
            }
        }

        logger.log("Загружен топ-10, записей: " + top10.size());
        return top10;
    }

    public List<PlayerStat> getPlayerStats(String nickname) throws SystemException {
        logger.log("Получение статистики для игрока: " + nickname);
        List<PlayerStat> allStats = loadStatistics();
        List<PlayerStat> playerStats = new ArrayList<>();
        for (PlayerStat stat : allStats) {
            if (stat.getNickname().equals(nickname)) {
                playerStats.add(stat);
            }
        }
        logger.log("Найдено побед: " + playerStats.size());
        return playerStats;
    }

}
