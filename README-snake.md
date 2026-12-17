# Snake Game

A simple **Java Swing** Snake game with a light purple theme, levels, moving obstacle bars, sound effects, and a saved high score.

## File

- `SnakeGame.java` — Main Java Swing window (`SnakeGame`) and game panel (`GamePanel`).

## Controls

- **Arrow keys** or **W, A, S, D:** Move the snake.
- **Space** or **Restart button:** Start a new game after Game Over.

## Features

- **Round Snake and Food:** Drawn on a 22 x 18 grid with `Graphics2D`.
- **Levels and Speed:** The level increases with the score, and the snake gets faster as the level goes up.
- **Moving Obstacle Bars:** Level 1 has no obstacles; starting at level 2, groups of 4-block obstacle bars appear and move to new random spots each time the snake eats food.
- **Collisions and Game Over:** Hitting a wall, an obstacle bar, or the snake's own body ends the game.
- **Sound Effects:** Plays synthesized tones when eating food, leveling up, and on Game Over.
- **Saved High Score:** Stores the best score in `.snake_highscore.txt` inside the user home folder.
- **Light Purple Theme:** Uses RGB colors `(243, 236, 255)`, `(231, 218, 252)`, `(111, 66, 214)`, `(157, 114, 240)`, `(232, 74, 155)`, `(76, 48, 128)`, and `(56, 36, 92)`.
