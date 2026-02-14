package com.selfdriving;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HighScoreManager {
    private static final int MAX_SCORES = 10;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static class ScoreEntry {
        public int score;
        public String date;
        public String mode;

        public ScoreEntry(int score, String date, String mode) {
            this.score = score;
            this.date = date;
            this.mode = mode;
        }

        @Override
        public String toString() {
            return score + "|" + date + "|" + mode;
        }

        public static ScoreEntry fromString(String str) {
            String[] parts = str.split("\\|");
            if (parts.length == 3) {
                return new ScoreEntry(Integer.parseInt(parts[0]), parts[1], parts[2]);
            }
            return null;
        }
    }

    public static void addScore(int score, String mode) {
        List<ScoreEntry> scores = getHighScores();
        String date = LocalDateTime.now().format(DATE_FORMAT);
        scores.add(new ScoreEntry(score, date, mode));

        scores.sort(Comparator.comparingInt((ScoreEntry e) -> e.score).reversed());

        if (scores.size() > MAX_SCORES) {
            scores = scores.subList(0, MAX_SCORES);
        }

        saveScores(scores);
    }

    public static List<ScoreEntry> getHighScores() {
        String scoresData = LocalStorage.get("highScores");
        List<ScoreEntry> scores = new ArrayList<>();

        if (scoresData != null && !scoresData.isEmpty()) {
            String[] entries = scoresData.split(";");
            for (String entry : entries) {
                ScoreEntry scoreEntry = ScoreEntry.fromString(entry);
                if (scoreEntry != null) {
                    scores.add(scoreEntry);
                }
            }
        }

        return scores;
    }

    private static void saveScores(List<ScoreEntry> scores) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < scores.size(); i++) {
            sb.append(scores.get(i).toString());
            if (i < scores.size() - 1) {
                sb.append(";");
            }
        }
        LocalStorage.set("highScores", sb.toString());
    }

    public static void clearScores() {
        LocalStorage.remove("highScores");
    }

    public static boolean isHighScore(int score) {
        List<ScoreEntry> scores = getHighScores();
        if (scores.size() < MAX_SCORES) {
            return true;
        }
        return score > scores.get(scores.size() - 1).score;
    }
}