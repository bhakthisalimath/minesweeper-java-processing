# Minesweeper (Processing 3) — Java/Gradle Pinned Build

![Java](https://img.shields.io/badge/Java-8.0.482--zulu-blue)
![Gradle](https://img.shields.io/badge/Gradle-7.6.4%20(wrapper)-green)
![Processing](https://img.shields.io/badge/Processing-3.3.7-orange)
![Platform](https://img.shields.io/badge/Platform-macOS%20%7C%20Windows-lightgrey)

A graphical **Minesweeper** implementation built with **Processing** and packaged with a **Gradle wrapper** so anyone can run it with the correct versions.

---

## ✨ Features

- Click-to-reveal tiles (left-click)
- Right-click to place or remove flags on suspected mines
- Adjacent mine counts (1–8) with distinct colours on revealed safe tiles
- Auto-reveal cascade: revealing a tile with zero adjacent mines opens connected safe regions
- Mine explosion animation on loss (multi-frame sprites mine0–mine9)
- Win / loss detection (“You win!” when all non-mine tiles are revealed; “You lost!” when a mine is revealed)
- Timer in the top bar (updates every second)
- Press **R** to restart with a fresh board
- Configurable mine count via command-line (default 100)

**Board size:** 27×18 tiles (864×640 window, 32px cells, 64px top bar).

---

## ✅ Versions (Important)

This repo is pinned to a known-working combo:

| Component | Version |
|---|---|
| **Java** | **8.0.482-zulu** |
| **Gradle** | **7.6.4** (via `./gradlew`) |
| **Processing** | **3.3.7** (`org.processing:core:3.3.7`) |

### Why Java 8?
Processing 3 on macOS with modern JDKs (11+) can crash due to removed Apple EAWT APIs such as `com.apple.eawt.QuitHandler`.
This project is configured and verified to run reliably on **Java 8**.

> You’ll see an error like: `NoClassDefFoundError: com/apple/eawt/QuitHandler` if you run with Java 11/17/21.

---

## 📁 Project Structure (as in this repo)

This is the layout inside `Game/` (matches the VS Code tree):

```
Game/
├── src/
│   ├── main/java/
│   │   └── minesweeper/
│   │       ├── App.java
│   │       ├── Tile.java
│   │       └── Mine.java
│   └── main/resources/minesweeper/
│       ├── tile.png
│       ├── tile1.png
│       ├── tile2.png
│       ├── flag.png
│       ├── mine0.png … mine9.png
│       └── wall0.png
├── src/test/java/minesweeper/
│   └── (add unit tests here)
├── gradle/wrapper/
│   ├── gradle-wrapper.jar
│   └── gradle-wrapper.properties
├── .sdkmanrc
├── .gitignore
├── build.gradle
├── gradlew
├── gradlew.bat
└── README.md
```

> Note: `build/` and `.gradle/` are generated locally and **should not be committed**.

---

## 🚀 Quick Start (Mac / Linux)

### 1) Go to the project
From repo root:
```bash
cd Game
```

### 2) Use Java 8 (recommended: SDKMAN)

Install Java 8 (Zulu) once:
```bash
sdk install java 8.0.482-zulu
```

Activate it (this folder already contains `.sdkmanrc`):
```bash
sdk env
java -version
```

Expected:
```
openjdk version "1.8.0_482"
```

### 3) Run the game (use the wrapper)
```bash
./gradlew clean run -x test
```

Optional: custom mine count (e.g. 80):
```bash
./gradlew run --args="80"
```

---

## 🪟 Quick Start (Windows)

```bat
cd Game
gradlew.bat clean run -x test
```

---

## 🎮 How to Play

1. **Left-click** a tile to reveal it.
   - If it’s a mine → game over; explosion animation runs.
   - If it has zero adjacent mines → all connected safe tiles in that region auto-reveal.
   - Otherwise → a number (1–8) appears (how many mines are in the 8 neighbouring cells).
2. **Right-click** a tile to place or remove a flag (mark suspected mines).
3. Press **R** to restart (new board, same size and mine count).
4. **Win:** Reveal every non-mine tile. **Lose:** Reveal any mine.

---

## 🏗️ Architecture (Technical)

### `App.java`
- Processing entry point (`PApplet.main(...)`); `main(String[] args)` can parse optional mine count from `args[0]`.
- Manages the render loop and drawing (window size, FPS, top bar, timer, win/loss text).
- Handles input: `mouseReleased()` for reveal (left) and flag (right); `keyPressed()` for **R** (restart).
- Loads and caches sprites from `src/main/resources/minesweeper/` via `getSprite(String)`.
- Initialises the board (grid of `Tile`), places mines randomly via `Tile.plantMine()`, and detects win (all non-mine tiles revealed) and loss (mine revealed, triggers explosion cascade).

### `Tile.java`
- Represents a single board cell (position, revealed, flagged, optional `Mine`, adjacent-mine count).
- Draws the tile (unrevealed/hover/pressed/revealed sprite), flag overlay, and adjacent-mine number (colour from `App.mineCountColour`). When game over and tile has a mine, draws the mine’s explosion sprite.
- Handles reveal and flag; drives auto-reveal cascade (tiles with an adjacent revealed “empty” tile get revealed) and explosion propagation to neighbouring mines.
- `getAdjacentTiles(App)` returns the up to 8 neighbouring tiles; `countAdjacentMines(App)` computes and stores the count used for display and cascade logic.

### `Mine.java`
- Holds mine state: explosion animation frame (0–9) and whether it is exploding.
- `getSprite(App)` returns the current frame sprite (`mine0`–`mine9`). `incrementMineAnimation()` advances the frame; `tick()` and `explode()` drive the animation when the game is lost.

---

## 🧪 Tests

Tests can live here:
```
src/test/java/minesweeper/
```

Run:
```bash
./gradlew test
```

Generate JaCoCo coverage:
```bash
./gradlew test jacocoTestReport
```

---

## 🧯 Troubleshooting (Common Fixes)

### 1) `NoClassDefFoundError: com/apple/eawt/QuitHandler`
You’re not using Java 8.

Fix:
```bash
cd Game
sdk use java 8.0.482-zulu
# or (preferred, reads .sdkmanrc):
sdk env
./gradlew --stop
./gradlew clean run -x test
```

### 2) `gradle: command not found` or Gradle/JDK mismatch
⚠️ Do NOT use system `gradle` (e.g., `gradle run`).
This project must be run using the included wrapper (`./gradlew`) to guarantee Gradle 7.6.4.
```bash
./gradlew run
```

### 3) `Permission denied` running `./gradlew`
```bash
chmod +x gradlew
./gradlew run
```

### 4) Fresh clone takes time
First run downloads dependencies (Processing). Later runs are faster.

---

## 🧩 Permanent Project Setup (No Repeating This Again)

This repo includes `.sdkmanrc` inside `Game/`:

```
java=8.0.482-zulu
```

To auto-switch Java when entering the folder:

1. Edit SDKMAN config:
```bash
nano ~/.sdkman/etc/config
```

2. Ensure:
```
sdkman_auto_env=true
```

Then simply:
```bash
cd Game
sdk env
```

---

## 🧼 Git Hygiene

Recommended `.gitignore` entries (already included):

- `.gradle/`
- `build/`
- `.vscode/`

---

## 💼 Recruiter Notes (What this demonstrates)

- Clean **OOP design** with clear responsibilities per class (`App`, `Tile`, `Mine`)
- Event-driven GUI programming (Processing)
- Resource loading and caching (sprites from classpath)
- Game logic: win/loss, timer, cascade reveal, explosion propagation
- Build tooling + dependency management (Gradle wrapper)
- Environment pinning + reproducible runs (`.sdkmanrc` + Java 8)
- Debugging and resolving real cross-version runtime issues on macOS

---

## 👩‍💻 Author

**Bhakthi Salimath**  
University of Sydney — INFO1113 / COMP9003
