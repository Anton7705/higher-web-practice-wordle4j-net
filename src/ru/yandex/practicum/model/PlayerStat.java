package ru.yandex.practicum.model;



public class PlayerStat {
    private String nickname;
    private int attempts;
    private boolean usedHint;
    private String date;
    private String word;

    public PlayerStat() {}

    public PlayerStat(String nickname, int attempts, boolean usedHint) {
        this.nickname = nickname;
        this.attempts = attempts;
        this.usedHint = usedHint;
        this.date = new java.util.Date().toString();
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public boolean isUsedHint() {
        return usedHint;
    }

    public void setUsedHint(boolean usedHint) {
        this.usedHint = usedHint;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }
}
