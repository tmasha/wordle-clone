package csce314.wordle;

/**
 * Entry point used by the standalone "fat" jar.
 *
 * JavaFX refuses to start when the class with {@code main} extends {@code Application}
 * and JavaFX is on the classpath instead of the module path, so this plain class
 * just hands off to {@link Main}.
 */
public final class Launcher {
    private Launcher() {
    }

    public static void main(String[] args) {
        Main.main(args);
    }
}
