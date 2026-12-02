# 📕 JavaFX Wordle Clone

Final project for CSCE 314: Programming Languages. A desktop Wordle game written in Java with JavaFX.

<img src="docs/screenshot.png" alt="Screenshot of the game" width="360">

## Download and play (no Java needed)

1. Go to the [**Releases**](https://github.com/tmasha/wordle-clone/releases) page and download the zip for your computer:
   - **Windows:** `Wordle-windows.zip`. Unzip it and run `Wordle\Wordle.exe`.
   - **macOS (Apple Silicon):** `Wordle-macos.zip`. Unzip it and open `Wordle.app`. The app isn't signed, so the first time
     macOS will block it. Right-click `Wordle.app`, pick **Open**, then **Open** again.
   - **Linux:** `Wordle-linux.zip`. Unzip it and run `Wordle/bin/Wordle`.
2. That's it. Each download includes its own copy of Java.

> No release yet? Open the [**Actions**](https://github.com/tmasha/wordle-clone/actions) tab, click the latest
> successful **Build** run, and download your platform from the **Artifacts** section at the bottom.

## How to play

- Guess the hidden 5-letter word in 6 tries.
- Type on your keyboard or click the on-screen keys. **Enter** submits and **Backspace** deletes.
- After each guess the tiles change color:
  - 🟩 **Green**: right letter, right spot.
  - 🟨 **Yellow**: the letter is in the word but in a different spot.
  - ⬛ **Gray**: the letter isn't in the word, or you've already used every copy of it.
- Duplicate letters are scored like the real game. If the answer has one `E` and you guess two, only one of them lights up.
- The on-screen keyboard shows what you've learned about each letter.
- You can't type a letter you've already ruled out (gray).

### Buttons

| Button       | What it does |
|--------------|--------------|
| **New Game** | Starts over with a new random word. |
| **Save**     | Saves the game you're playing so you can come back to it later. |
| **Load**     | Picks up your last saved game. |
| **Stats**    | Shows games played, win %, streaks, and how many guesses your wins took. Press **Esc** or click outside to close it. |

Stats are updated automatically at the end of every game, win or lose.

### Where your data lives

Your stats are kept in `Stats.txt` and your saved game in `PrevGame.txt`. Both are created with new-player values
the first time the game starts.

- **Running from source** (`./mvnw javafx:run` or an IDE): both files are in the project folder, next to `pom.xml`.
  They're listed in `.gitignore`, so your personal stats never get committed.
- **Downloaded app:** the app can't write inside itself, so the files go in a `.wordle-clone` folder in your home
  directory (`C:\Users\<you>\.wordle-clone\` on Windows, `~/.wordle-clone/` on macOS and Linux).

Delete `Stats.txt` to reset your stats. A fresh one is created the next time you play.

## Run from source

You need **JDK 21 or newer**. You don't need to install Maven or JavaFX separately, because the Maven wrapper
(`mvnw`) downloads everything the first time.

```bash
git clone https://github.com/tmasha/wordle-clone.git
cd wordle-clone
./mvnw javafx:run
```

On Windows, use `mvnw.cmd javafx:run` instead of `./mvnw javafx:run`.

In IntelliJ, open the folder as a Maven project. Then run the Maven goal `javafx:run`, or run `csce314.wordle.Launcher`.

### Build a single runnable jar

```bash
./mvnw package
java -jar target/wordle.jar
```

The jar contains JavaFX for the operating system it was built on, so build it on the same kind of computer you'll play on.
On most systems you can also double-click it.

### Build the native app yourself

```bash
./mvnw package
cp target/Wordle-*.jar target/modules/
jpackage --type app-image --name Wordle --app-version 1.0.0 --module-path target/modules --module csce314.wordle/csce314.wordle.Main --dest target/dist
```

The app ends up in `target/dist/`.

## Publishing a new release

The GitHub Actions workflow in `.github/workflows/build.yml` builds the Windows, macOS, and Linux versions on every push.
To publish them on the Releases page, push a version tag:

```bash
git tag v1.0.0 && git push origin v1.0.0
```

## Project layout

```
src/main/java/csce314/wordle/
  Main.java        starts the app, sizes the window, and scales the game to fit it
  Launcher.java    entry point for the standalone jar
  Controller.java  game logic: input, scoring, save/load, stats screen
  Storage.java     reads and writes Stats.txt and PrevGame.txt
src/main/resources/csce314/wordle/
  UI.fxml          layout (open with SceneBuilder)
  style.css        colors, fonts, and sizes
  Words.txt        the 2,309 possible answers
```
