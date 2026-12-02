package csce314.wordle;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/**
 * Saves stats and the saved game in a ".wordle-clone" folder in the user's home directory,
 * so they survive restarts and work the same from an IDE, a jar, or the packaged app.
 */
public final class Storage {
    private final Path dir;

    public Storage() {
        this(Path.of(System.getProperty("user.home"), ".wordle-clone"));
    }

    public Storage(Path dir) {
        this.dir = dir;
    }

    public Path dir() {
        return dir;
    }

    /** Lifetime statistics. */
    public static final class Stats {
        public int played;
        public int wins;
        public int currentStreak;
        public int maxStreak;
        /** distribution[i] = games won in i + 1 guesses. */
        public final int[] distribution = new int[6];

        public void record(boolean won, int guessCount) {
            played++;
            if (won) {
                wins++;
                currentStreak++;
                maxStreak = Math.max(maxStreak, currentStreak);
                distribution[guessCount - 1]++;
            } else {
                currentStreak = 0;
            }
        }

        public int winPercent() {
            return played == 0 ? 0 : (int) Math.round(100.0 * wins / played);
        }
    }

    public Stats loadStats() {
        Stats s = new Stats();
        Path file = dir.resolve("stats.properties");
        if (!Files.exists(file)) return s;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            p.load(r);
            s.played = intOf(p, "played");
            s.wins = intOf(p, "wins");
            s.currentStreak = intOf(p, "currentStreak");
            s.maxStreak = intOf(p, "maxStreak");
            for (int i = 0; i < 6; i++) {
                s.distribution[i] = intOf(p, "guesses." + (i + 1));
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not read stats, starting fresh: " + e.getMessage());
            return new Stats();
        }
        return s;
    }

    public void saveStats(Stats s) throws IOException {
        Properties p = new Properties();
        p.setProperty("played", String.valueOf(s.played));
        p.setProperty("wins", String.valueOf(s.wins));
        p.setProperty("currentStreak", String.valueOf(s.currentStreak));
        p.setProperty("maxStreak", String.valueOf(s.maxStreak));
        for (int i = 0; i < 6; i++) {
            p.setProperty("guesses." + (i + 1), String.valueOf(s.distribution[i]));
        }
        Files.createDirectories(dir);
        try (Writer w = Files.newBufferedWriter(dir.resolve("stats.properties"), StandardCharsets.UTF_8)) {
            p.store(w, "Wordle clone statistics");
        }
    }

    /** A saved game: the answer, then each submitted guess on its own line. */
    public void saveGame(String word, List<String> guesses) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(word);
        lines.addAll(guesses);
        Files.createDirectories(dir);
        Files.write(dir.resolve("saved-game.txt"), lines, StandardCharsets.UTF_8);
    }

    public Optional<List<String>> loadGame() throws IOException {
        Path file = dir.resolve("saved-game.txt");
        if (!Files.exists(file)) return Optional.empty();
        List<String> lines = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!line.isBlank()) lines.add(line.trim().toLowerCase());
        }
        return lines.isEmpty() ? Optional.empty() : Optional.of(lines);
    }

    private static int intOf(Properties p, String key) {
        return Integer.parseInt(p.getProperty(key, "0").trim());
    }
}
