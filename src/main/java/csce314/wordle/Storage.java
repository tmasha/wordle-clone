package csce314.wordle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reads and writes Stats.txt and PrevGame.txt.
 *
 * When the game is run from the project folder (e.g. ./mvnw javafx:run or from an IDE) the files live
 * in the project root, next to pom.xml (they're gitignored). The packaged app can't write inside itself,
 * so it keeps them in a ".wordle-clone" folder in the user's home directory instead.
 *
 * Both files are created with new-player values the first time the game starts.
 *
 * Stats.txt, one number per line:
 *   games played, wins, current streak, max streak,
 *   then wins in 1, 2, 3, 4, 5 and 6 guesses.
 *
 * PrevGame.txt: empty if nothing is saved, otherwise the answer on the first line
 * followed by each guess made so far, one per line.
 */
public final class Storage {
    private static final String STATS_FILE = "Stats.txt";
    private static final String SAVE_FILE = "PrevGame.txt";

    private final Path dir;

    public Storage() {
        this(defaultDir());
    }

    public Storage(Path dir) {
        this.dir = dir;
    }

    /** The project root when running from source, otherwise ~/.wordle-clone. */
    static Path defaultDir() {
        Path cwd = Path.of("").toAbsolutePath();
        if (Files.exists(cwd.resolve("pom.xml")) && Files.isDirectory(cwd.resolve("src/main/java/csce314/wordle"))) {
            return cwd;
        }
        return Path.of(System.getProperty("user.home"), ".wordle-clone");
    }

    public Path dir() {
        return dir;
    }

    /** Creates Stats.txt and PrevGame.txt with new-player values if they don't exist yet. */
    public void init() {
        try {
            Files.createDirectories(dir);
            if (!Files.exists(dir.resolve(STATS_FILE))) saveStats(new Stats());
            if (!Files.exists(dir.resolve(SAVE_FILE))) Files.writeString(dir.resolve(SAVE_FILE), "");
        } catch (IOException e) {
            System.err.println("Couldn't create the stats/save files in " + dir + ": " + e.getMessage());
        }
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
        Path file = dir.resolve(STATS_FILE);
        try {
            if (!Files.exists(file)) return s;
            List<Integer> nums = new ArrayList<>();
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) nums.add(Integer.parseInt(line.trim()));
            }
            if (nums.size() < 10) throw new IllegalStateException("expected 10 numbers, found " + nums.size());
            s.played = nums.get(0);
            s.wins = nums.get(1);
            s.currentStreak = nums.get(2);
            s.maxStreak = nums.get(3);
            for (int i = 0; i < 6; i++) {
                s.distribution[i] = nums.get(4 + i);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Couldn't read " + STATS_FILE + ", starting fresh: " + e.getMessage());
            return new Stats();
        }
        return s;
    }

    public void saveStats(Stats s) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(String.valueOf(s.played));
        lines.add(String.valueOf(s.wins));
        lines.add(String.valueOf(s.currentStreak));
        lines.add(String.valueOf(s.maxStreak));
        for (int count : s.distribution) {
            lines.add(String.valueOf(count));
        }
        Files.createDirectories(dir);
        Files.write(dir.resolve(STATS_FILE), lines, StandardCharsets.UTF_8);
    }

    /** Saves the answer, then each submitted guess on its own line. */
    public void saveGame(String word, List<String> guesses) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(word);
        lines.addAll(guesses);
        Files.createDirectories(dir);
        Files.write(dir.resolve(SAVE_FILE), lines, StandardCharsets.UTF_8);
    }

    /** The saved answer and guesses, or empty if nothing has been saved. */
    public Optional<List<String>> loadGame() throws IOException {
        Path file = dir.resolve(SAVE_FILE);
        if (!Files.exists(file)) return Optional.empty();
        List<String> lines = new ArrayList<>();
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (!line.isBlank()) lines.add(line.trim().toLowerCase());
        }
        return lines.isEmpty() ? Optional.empty() : Optional.of(lines);
    }
}
