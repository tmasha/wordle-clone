package csce314.wordle;

import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Controller {
    // tile colors
    static final String GREEN = "#538d4e";
    static final String YELLOW = "#b59f3b";
    static final String GRAY = "#3a3a3c";
    static final String KEY_DEFAULT = "#818384";

    // get the board panes
    @FXML Pane a1, a2, a3, a4, a5,
         b1, b2, b3, b4, b5,
         c1, c2, c3, c4, c5,
         d1, d2, d3, d4, d5,
         e1, e2, e3, e4, e5,
         f1, f2, f3, f4, f5,
    wordPane;

    private Pane[][] panes = new Pane[6][5];

    @FXML GridPane board;

    @FXML Label wordLabel;

    // the stats overlay (shown on top of the board instead of sliding the board over)
    @FXML Pane statsGroup;

    // keyboard
    @FXML Button a, b, c, d, e, f, g, h, i, j, k, l, m, n, o, p, q, r, s, t, u, v, w, x, y, z, enter, backspace;

    Button[] buttons = new Button[28];

    Label[] barLabels = new Label[6];

    @FXML Rectangle bar1, bar2, bar3, bar4, bar5, bar6;

    Rectangle[] bars = new Rectangle[6];

    @FXML Label played, winP, currS, maxS, i11, i21, i31, i41, i51, i61;

    // any vars unrelated to the FXML:

    // word stuff
    private Scene scene;
    int[] counts = new int[26]; // number of occurrences of letter in word

    private String word; // word user needs to guess
    private Stack<Character> guess; // the guess we are building
    private HashSet<Character> seen; // seen letters to not reuse
    private final List<String> submitted = new ArrayList<>(); // guesses entered so far (for saving)
    private final int[] keyState = new int[26]; // 0 = unused, 1 = gray, 2 = yellow, 3 = green
    private boolean win = false;
    private int paneRow;
    private int paneColumn;

    private boolean gameOver = false;

    private final List<String> wordList = new ArrayList<>();
    private final Set<String> wordSet = new HashSet<>();
    private final Storage storage = new Storage();
    Random random = new Random();


    void setScene(Scene sc) {
        scene = sc;
        // an event filter sees keys before any button does, so ENTER never "clicks" a button by accident
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPress);
    }

    // FXMLLoader calls this automatically once all the @FXML fields are filled in
    @FXML void initialize() {
        // load in the words (read from inside the jar, so this works wherever the app is started from)
        try (InputStream in = Main.class.getResourceAsStream("Words.txt")) {
            Scanner scanner = new Scanner(Objects.requireNonNull(in, "Words.txt is missing"), StandardCharsets.UTF_8);
            while (scanner.hasNext()) {
                String wd = scanner.next().trim().toLowerCase();
                if (wd.length() == 5) wordList.add(wd);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        wordSet.addAll(wordList);

        // make sure Stats.txt and PrevGame.txt exist (new-player values the first time)
        storage.init();

        paneRow = 0;
        paneColumn = 0;
        guess = new Stack<>();
        seen = new HashSet<>();

        bars = new Rectangle[]{bar1, bar2, bar3, bar4, bar5, bar6};
        barLabels = new Label[]{i11, i21, i31, i41, i51, i61};

        panes = new Pane[][]{
                {a1, a2, a3, a4, a5},
                {b1, b2, b3, b4, b5},
                {c1, c2, c3, c4, c5},
                {d1, d2, d3, d4, d5},
                {e1, e2, e3, e4, e5},
                {f1, f2, f3, f4, f5},
        };

        // buttons (index = letter - 'a', then enter and backspace)
        buttons = new Button[]{a, b, c, d, e, f, g, h, i, j, k, l, m, n, o, p, q, r, s, t, u, v, w, x, y, z,
                enter, backspace};

        initializeRound();
    }

    @FXML void initializeRound() {
        System.out.println("Choosing word:");
        moveStatsOut();
        chooseWord();
        guess.clear();
        seen.clear();
        submitted.clear();
        Arrays.fill(keyState, 0);
        gameOver = false;
        paneRow = 0;
        paneColumn = 0;

        showMessage("", false);

        Arrays.fill(counts, 0);
        for (char ch : word.toCharArray()) {
            ++counts[ch - 'a'];
        }
        win = false;
        for (int row = 0; row < 6; ++row) {
            for (int col = 0; col < 5; ++col) {
                colorTile(panes[row][col], null);
                labelOf(panes[row][col]).setText("");
            }
        }

        // reset keyboard colors
        for (Button button : buttons) {
            button.setStyle("-fx-background-color: " + KEY_DEFAULT + ";");
        }
    }

    // choose a random word and set word to it
    void chooseWord() {
        word = wordList.get(random.nextInt(wordList.size()));
        System.out.println("Word: " + word);
    }



    // all input stuff

    void handleInput(String in) {
        showMessage("", false);

        // if the game is complete, do not accept input
        if (gameOver) {
            showMessage("PRESS \"NEW GAME\" TO PLAY AGAIN", false);
        }

        // handle input = backspace
        else if (in.equals("backspace")) {

            // go to next input if guess is empty, otherwise pop stack
            if (!guess.empty()) {
                if (paneColumn > 0) --paneColumn;

                Label label = labelOf(panes[paneRow][paneColumn]);
                label.setText("");
                colorTile(panes[paneRow][paneColumn], null);
                guess.pop();
            }

        }

        // handle input = enter
        else if (in.equals("enter")) {
            // break if guess is full word, otherwise next input
            if (guess.size() == 5) {
                // build the g string
                String gs = "";
                for (char ch : guess) {
                    gs += ch;
                }

                // check if word is a valid word
                if (wordSet.contains(gs)) {
                    guess.clear();
                    handleGuess(gs);
                    paneColumn = 0;
                } else {
                    // leave the letters in place so the player can backspace and fix them
                    showMessage(gs.toUpperCase() + " IS NOT IN THE WORD LIST", false);
                    shakeRow();
                }

            } else {
                showMessage("NOT ENOUGH LETTERS", false);
                shakeRow();
            }
        }

        // handle input = letter (only a-z)
        else if (in.length() == 1 && in.charAt(0) >= 'a' && in.charAt(0) <= 'z') {

            char ch = in.charAt(0);
            // if letter good and stack not full add it, otherwise continue
            if (seen.contains(ch)) {
                showMessage("YOU ALREADY RULED OUT " + Character.toUpperCase(ch), false);
            }
            else if (guess.size() < 5) {
                Pane currPane = panes[paneRow][paneColumn];
                labelOf(currPane).setText(String.valueOf(ch).toUpperCase());
                currPane.setStyle("-fx-border-color: #565758;"); // typed-in tiles get a lighter border
                guess.push(ch);
                if (paneColumn < 5) ++paneColumn;
            }

        }

        // do nothing otherwise
    }



    // save the game as is
    @FXML void saveGame() {
        // if game over don't save
        if (gameOver) {
            showMessage("GAME IS OVER, NOTHING TO SAVE", false);
            return;
        }
        try {
            storage.saveGame(word, submitted);
            showMessage("GAME SAVED", false);
        } catch (IOException ex) {
            showMessage("COULDN'T SAVE: " + ex.getMessage(), false);
        }
    }

    // load the previous game
    @FXML void loadGame() {
        Optional<List<String>> saved;
        try {
            saved = storage.loadGame();
        } catch (IOException ex) {
            showMessage("COULDN'T LOAD: " + ex.getMessage(), false);
            return;
        }
        if (saved.isEmpty() || !wordSet.contains(saved.get().getFirst())) {
            showMessage("NO SAVED GAME YET", false);
            return;
        }

        initializeRound();
        List<String> lines = saved.get();
        word = lines.getFirst();
        Arrays.fill(counts, 0);
        for (char ch : word.toCharArray()) {
            ++counts[ch - 'a'];
        }
        // replay each saved guess so the board and keyboard colors come back exactly
        for (String old : lines.subList(1, lines.size())) {
            if (gameOver || old.length() != 5) break;
            for (int col = 0; col < 5; ++col) {
                labelOf(panes[paneRow][col]).setText(String.valueOf(old.charAt(col)).toUpperCase());
            }
            handleGuess(old);
        }
        showMessage("GAME LOADED", false);
    }

    // use this function in SceneBuilder
    @FXML void handleButtonClicked(ActionEvent ev) {
        Button btn = (Button) ev.getSource();
        if (btn == enter) {
            handleInput("enter");
        } else if (btn == backspace) {
            handleInput("backspace");
        } else {
            handleInput(btn.getText().toLowerCase());
        }
    }

    void handleKeyPress(KeyEvent ev) {
        if (statsGroup.isVisible()) {
            // while the stats are up, ESC/ENTER just close them
            if (ev.getCode() == KeyCode.ESCAPE || ev.getCode() == KeyCode.ENTER) moveStatsOut();
            ev.consume();
            return;
        }

        if (ev.getCode() == KeyCode.ENTER) {
            handleInput("enter");
        } else if (ev.getCode() == KeyCode.BACK_SPACE) {
            handleInput("backspace");
        } else if (ev.getCode().isLetterKey()) {
            handleInput(ev.getCode().getName().toLowerCase());
        } else {
            return;
        }
        ev.consume();
    }

    void handleGuess(String gs) {
        // make a temp array that copies counts, so we can use it without affecting counts
        int[] temp = new int[26];
        System.arraycopy(counts, 0, temp, 0, 26);

        int corrects = 0; // keep track of correctly placed letters
        boolean[] isGreen = new boolean[5];

        // pass 1: right letter in right place. Greens go first, so they "use up" their letter
        // before any yellows are handed out.
        for (int col = 0; col < 5; ++col) {
            char curr = gs.charAt(col);
            if (curr == word.charAt(col)) {
                isGreen[col] = true;
                --temp[curr - 'a'];
                ++corrects;
                colorTile(panes[paneRow][col], GREEN);
                colorKey(curr, 3);
            }
        }

        // pass 2: everything that isn't green
        for (int col = 0; col < 5; ++col) {
            if (isGreen[col]) continue;
            char curr = gs.charAt(col);

            // right letter in not right place, and there are still copies of it left over
            if (temp[curr - 'a'] > 0) {
                --temp[curr - 'a'];
                colorTile(panes[paneRow][col], YELLOW);
                colorKey(curr, 2);
            }

            // wrong letter
            else if (word.indexOf(curr) == -1) {
                colorTile(panes[paneRow][col], GRAY);
                seen.add(curr);
                colorKey(curr, 1);
            }

            // the user entered too many of a correct letter, oh noes! :(
            else {
                colorTile(panes[paneRow][col], GRAY);
            }
        }

        submitted.add(gs);

        // increment the Row and set the Column to 0 for the next guess.
        ++paneRow;
        paneColumn = 0;

        // handle when the game ends
        if (corrects == 5 || paneRow == 6) {
            gameOver = true;
            if (corrects == 5) win = true;
            showMessage(win ? "NICE! THE WORD WAS " + word.toUpperCase() : "THE WORD WAS " + word.toUpperCase(), true);
            stats();
        }

    }


    // record the finished game and show the stats
    void stats() {
        Storage.Stats st = storage.loadStats();
        st.record(win, paneRow);
        try {
            storage.saveStats(st);
        } catch (IOException ex) {
            System.err.println("Couldn't save stats: " + ex.getMessage());
        }
        showStats(st, win ? paneRow : -1);
    }

    // the "Stats" button
    @FXML void showStats() {
        showStats(storage.loadStats(), -1);
    }

    private void showStats(Storage.Stats st, int highlightRow) {
        int locMax = 1;
        for (int val : st.distribution) locMax = Math.max(locMax, val);

        for (int row = 0; row < 6; ++row) {
            int val = st.distribution[row];
            // bars are at least wide enough to fit the number, and the biggest one is 260px
            bars[row].setWidth(Math.max(24, (double) val / locMax * 260.0));
            bars[row].getStyleClass().setAll("bar", row + 1 == highlightRow ? "bar-highlight" : "bar");
            barLabels[row].setText(String.valueOf(val));
        }

        played.setText(String.valueOf(st.played));
        winP.setText(String.valueOf(st.winPercent()));
        maxS.setText(String.valueOf(st.maxStreak));
        currS.setText(String.valueOf(st.currentStreak));

        moveStatsIn();
    }

    @FXML void moveStatsIn() {
        statsGroup.setVisible(true);
    }

    @FXML void moveStatsOut() {
        statsGroup.setVisible(false);
    }

    // clicking the dark area around the stats card closes it
    @FXML void overlayClicked(MouseEvent ev) {
        if (ev.getTarget() == statsGroup) moveStatsOut();
    }



    // little helpers

    private static Label labelOf(Pane pane) {
        return (Label) pane.getChildren().getFirst();
    }

    private static void colorTile(Pane pane, String color) {
        if (color == null) {
            pane.setStyle("");
        } else {
            pane.setStyle("-fx-background-color: " + color + "; -fx-border-color: " + color + ";");
        }
    }

    // keys only get "better" colors: a green key never turns back to yellow
    private void colorKey(char ch, int state) {
        int idx = ch - 'a';
        if (state <= keyState[idx]) return;
        keyState[idx] = state;
        String color = switch (state) {
            case 3 -> GREEN;
            case 2 -> YELLOW;
            default -> GRAY;
        };
        buttons[idx].setStyle("-fx-background-color: " + color + ";");
    }

    private void showMessage(String text, boolean highlight) {
        wordLabel.setText(text);
        wordPane.setStyle(text.isEmpty() ? "" : "-fx-background-color: " + (highlight ? GRAY : "transparent") + ";");
    }

    private void shakeRow() {
        for (Node tile : panes[paneRow]) {
            TranslateTransition tt = new TranslateTransition(Duration.millis(50), tile);
            tt.setFromX(0);
            tt.setByX(8);
            tt.setCycleCount(6);
            tt.setAutoReverse(true);
            tt.setOnFinished(ev -> tile.setTranslateX(0));
            tt.play();
        }
    }

}
