# Tank 2025 - JavaFX Game (BBM104 Assignment 4)

A 2D tank battle game developed using **JavaFX** for the **Introduction to Programming Laboratory II** course. The game features a player-controlled tank, enemy, destructible environments, and game state management.

## 🛠️ Tech Stack
* **Language:** Java 8 (Oracle JDK 1.8)
* **Framework:** JavaFX
* **IDE:** IntelliJ IDEA

## 🎮 Game Features
* **Player Mechanics:** Move in 4 cardinal directions and shoot bullets.
* **Enemy:** Enemies spawn randomly, move in random directions, and shoot at intervals.
* **Health System:** Player has **3 lives**. Getting hit triggers an explosion effect and respawn logic.
* **Map System:**
    * **Indestructible Walls:** Block movement and bullets.
    * **Destructible Elements:** Bullets create small explosion effects upon impact.
* **Game States:**
    * **Running:** Active gameplay.
    * **Paused:** Press 'P' to pause/resume.
    * **Game Over:** Displays score and options to restart or exit when lives reach 0.

## 🕹️ Controls
| Key | Action |
| :--- | :--- |
| **Arrow Keys** | Move Tank (Up, Down, Left, Right) |
| **X** | Shoot |
| **P** | Pause / Resume Game |
| **R** | Restart Game (during Pause or Game Over) |
| **ESC** | Exit Game |

## 🚀 How to Run
**Prerequisite:** Ensure you have the `assets` folder with game images in the same directory as your source code.

1. **Compile:**
javac Main.java

2. **Run:**
   java Main