package ru.yandex.practicum.model;


import java.util.List;

public class TopPlayersResponse {
    private List<PlayerStat> top10;
    private PlayerStat currentPlayer;

    public TopPlayersResponse(List<PlayerStat> top10, PlayerStat currentPlayer) {
        this.top10 = top10;
        this.currentPlayer = currentPlayer;
    }

    public List<PlayerStat> getTop10() {
        return top10;
    }

    public void setTop10(List<PlayerStat> top10) {
        this.top10 = top10;
    }

    public PlayerStat getCurrentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(PlayerStat currentPlayer) {
        this.currentPlayer = currentPlayer;
    }
}