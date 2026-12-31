# Number Guessing Game (Task 2)

A desktop number guessing game built with **Java Swing** for the **Oasis Infobyte Java Development Internship**.

## Features

- **Random Number Generation:** Picks a fresh secret number using `java.util.Random` at the start of every round.
- **Difficulty Levels (Bonus):**
  - **Easy:** `1–50`, `10` attempts
  - **Medium (Default):** `1–100`, `7` attempts
  - **Hard:** `1–200`, `5` attempts
- **Instant Hints:** After each valid guess, displays `"Too High!"`, `"Too Low!"`, or `"Correct!"`.
- **Attempt Tracking:** Shows attempts used, attempts remaining, a color-coded progress bar, and the list of guesses made in the current round.
- **Attempt Limit & Loss Handling:** Ends the round with `"You Lost!"` and reveals the secret number when attempts run out.
- **Multi-Round Scoreboard:** Tracks rounds played, rounds won, best score (fewest attempts), and displays a scrollable history formatted as `Round X — guessed in Y attempts`.
- **Play Again:** Start a new round anytime with the **Play Again** button (or by pressing `Enter` after a round finishes).
- **Input Validation:** Handles blank entries, non-numeric input, and out-of-range guesses without crashing or wasting an attempt.

## Tech Stack

- **Language:** Java 21
- **GUI:** Java Swing (no external dependencies)
- **Core APIs:** `java.util.Random`, `javax.swing.*`, `java.awt.*`

## Project Structure

```text
Java-Task2-NumberGuessingGame/
├── run.bat
├── README.md
└── src/com/oasis/guessing/
    ├── Main.java
    ├── Difficulty.java
    ├── RoundResult.java
    ├── GameEngine.java
    └── GameFrame.java
```

## How to Run

### Using `javac` / `java`

```bash
cd Java-Task2-NumberGuessingGame
javac -d out src/com/oasis/guessing/*.java
java -cp out com.oasis.guessing.Main
```

### On Windows

Double-click or run `run.bat` inside `Java-Task2-NumberGuessingGame/`.
