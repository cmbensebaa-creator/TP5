
package snakegame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SnakeGame extends JFrame {
    
    private static final Color BG_COLOR = new Color(243, 236, 255);
    private static final Color PANEL_COLOR = new Color(231, 218, 252);
    private static final Color GRID_LINE_COLOR = new Color(220, 204, 246);
    private static final Color SNAKE_HEAD_COLOR = new Color(111, 66, 214);
    private static final Color SNAKE_BODY_COLOR = new Color(157, 114, 240);
    private static final Color FOOD_COLOR = new Color(232, 74, 155);
    private static final Color OBSTACLE_COLOR = new Color(76, 48, 128);
    private static final Color TEXT_COLOR = new Color(56, 36, 92);
    private static final Color BTN_COLOR = new Color(214, 195, 248);

    public SnakeGame() {
        super("Snake Game - Violet Edition");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(BG_COLOR);
        root.setBorder(new EmptyBorder(12, 12, 12, 12));
        setContentPane(root);

        JLabel statusLabel = new JLabel("Score: 0   |   High Score: 0   |   Level: 1", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusLabel.setForeground(TEXT_COLOR);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(PANEL_COLOR);
        statusLabel.setBorder(new EmptyBorder(10, 12, 10, 12));

        GamePanel gamePanel = new GamePanel(statusLabel);

        JButton restartBtn = new JButton("Restart (Space)");
        restartBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        restartBtn.setBackground(BTN_COLOR);
        restartBtn.setForeground(TEXT_COLOR);
        restartBtn.setFocusPainted(false);
        restartBtn.setBorder(new EmptyBorder(8, 16, 8, 16));
        restartBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        restartBtn.addActionListener(e -> {
            gamePanel.resetGame();
            gamePanel.requestFocusInWindow();
        });

        root.add(statusLabel, BorderLayout.NORTH);
        root.add(gamePanel, BorderLayout.CENTER);
        root.add(restartBtn, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
    }

    private static class GamePanel extends JPanel implements KeyListener {
        private static final int COLS = 22;
        private static final int ROWS = 18;
        private static final int TILE = 24;
        private static final Path HIGH_SCORE_FILE =
            Paths.get(System.getProperty("user.home"), ".snake_highscore.txt");

        private final JLabel statusLabel;
        private final Random random = new Random();
        private final List<Point> snake = new ArrayList<>();
        private final List<Point> obstacles = new ArrayList<>();
        private final Timer timer;

        private Point food;
        private int dx = 1;
        private int dy = 0;
        private int nextDx = 1;
        private int nextDy = 0;
        private int score = 0;
        private int highScore = 0;
        private int level = 1;
        private boolean gameOver = false;

        GamePanel(JLabel statusLabel) {
            this.statusLabel = statusLabel;
            setPreferredSize(new Dimension(COLS * TILE, ROWS * TILE));
            setBackground(PANEL_COLOR);
            setFocusable(true);
            addKeyListener(this);

            highScore = loadHighScore();
            timer = new Timer(220, e -> tick());
            resetGame();
        }

        final void resetGame() {
            snake.clear();
            snake.add(new Point(6, ROWS / 2));
            snake.add(new Point(5, ROWS / 2));
            snake.add(new Point(4, ROWS / 2));

            dx = 1;
            dy = 0;
            nextDx = 1;
            nextDy = 0;
            score = 0;
            level = 1;
            gameOver = false;

            buildObstaclesForLevel(level);
            spawnFood();
            timer.setDelay(220);
            timer.restart();
            updateStatus();
            repaint();
        } 
        
        private void buildObstaclesForLevel(int lvl) {
            obstacles.clear();
            if (lvl < 2) {
              return;
            }
            int barCount = Math.min(5, 2 + (lvl - 2));
            int barLength = 4;
            Point head = snake.get(0);
            int placed = 0;
            int attempts = 0;
            while (placed < barCount && attempts < 300) {
               attempts++;
               boolean horizontal = random.nextBoolean();
               int maxX = horizontal ? COLS - barLength : COLS - 1;
               int maxY = horizontal ? ROWS - 1 : ROWS - barLength;
               int startX = random.nextInt(maxX + 1);
               int startY = random.nextInt(maxY + 1);
               List<Point> bar = new ArrayList<>();
               boolean valid = true;
               for (int i = 0; i < barLength; i++) {
                 Point p = horizontal ? new Point(startX + i, startY) : new Point(startX, startY + i);
                 boolean tooCloseToHead = Math.abs(p.x - head.x) <= 2 && Math.abs(p.y - head.y) <= 2;
                  if (tooCloseToHead || snake.contains(p) || obstacles.contains(p) || p.equals(food)) {
                     valid = false;
                     break;
                 }
                 bar.add(p);
                }
               if (valid) {
                  obstacles.addAll(bar);
                  placed++;
                }
             }
        }
        private void spawnFood() {
            Point candidate;
            do {
                candidate = new Point(random.nextInt(COLS), random.nextInt(ROWS));
            } while (snake.contains(candidate) || obstacles.contains(candidate));
            food = candidate;
        }

        private void tick() {
            if (gameOver) {
                return;
            }

            dx = nextDx;
            dy = nextDy;

            Point head = snake.get(0);
            Point newHead = new Point(head.x + dx, head.y + dy);

            boolean hitWall = newHead.x < 0 || newHead.x >= COLS || newHead.y < 0 || newHead.y >= ROWS;
            boolean hitObstacle = obstacles.contains(newHead);
            boolean hitSelf = snake.contains(newHead);

            if (hitWall || hitObstacle || hitSelf) {
                gameOver = true;
                timer.stop();
                playTone(220, 260, 0.35);

                if (score > highScore) {
                    highScore = score;
                    saveHighScore(highScore);
                }
                updateStatus();
                repaint();
                return;
            }

            snake.add(0, newHead);

            if (newHead.equals(food)) {
                score += 10;
                playTone(760, 75, 0.30);
                if (score > highScore) {
                    highScore = score;
                    saveHighScore(highScore);
                }

                int newLevel = 1 + (score / 30);
                if (newLevel > level) {
                    level = newLevel;
                    playTone(1040, 110, 0.30);
                    buildObstaclesForLevel(level);
                    int delay = Math.max(70, 220 - (level - 1) * 35);
                    timer.setInitialDelay(delay);
                    timer.setDelay(delay);
                    timer.restart();
                }
                spawnFood();
                updateStatus();
            } else {
                snake.remove(snake.size() - 1);
            }

            repaint();
        }

        private void updateStatus() {
            statusLabel.setText(
                "Score: " + score + "   |   High Score: " + highScore + "   |   Level: " + level
            );
        } 
        private void playTone(double freqHz, int durationMs, double volume) {
            new Thread(() -> {
            float sampleRate = 44100f;
            int numSamples = (int) (sampleRate * durationMs / 1000.0);
            byte[] buffer = new byte[numSamples];
            for (int i = 0; i < numSamples; i++) {
                double angle = 2.0 * Math.PI * i * freqHz / sampleRate;
                double fade = 1.0 - (double) i / numSamples;
                buffer[i] = (byte) (Math.sin(angle) * 127.0 * volume * fade);
            }
            javax.sound.sampled.AudioFormat format =
            new javax.sound.sampled.AudioFormat(sampleRate, 8, 1, true, false);
            try (javax.sound.sampled.SourceDataLine line =javax.sound.sampled.AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                line.write(buffer, 0, buffer.length);
                line.drain();
            } catch (javax.sound.sampled.LineUnavailableException ignored) {
            }
            }).start();
        }

       
        private int loadHighScore() {
            try {
                if (Files.exists(HIGH_SCORE_FILE)) {
                    String txt = Files.readString(HIGH_SCORE_FILE, StandardCharsets.UTF_8).trim();
                    return Integer.parseInt(txt);
                }
            } catch (IOException | NumberFormatException ignored) {
            }
            return 0;
        }

        private void saveHighScore(int value) {
            try {
                Files.writeString(HIGH_SCORE_FILE, String.valueOf(value), StandardCharsets.UTF_8);
            } catch (IOException ignored) {
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(GRID_LINE_COLOR);
            for (int x = 0; x <= COLS; x++) {
                g2.drawLine(x * TILE, 0, x * TILE, ROWS * TILE);
            }
            for (int y = 0; y <= ROWS; y++) {
                g2.drawLine(0, y * TILE, COLS * TILE, y * TILE);
            }

            g2.setColor(OBSTACLE_COLOR);
            for (Point ob : obstacles) {
                g2.fillRoundRect(ob.x * TILE + 2, ob.y * TILE + 2, TILE - 4, TILE - 4, 8, 8);
            }

            if (food != null) {
                g2.setColor(FOOD_COLOR);
                g2.fillOval(food.x * TILE + 3, food.y * TILE + 3, TILE - 6, TILE - 6);
            }
            for (int i = 0; i < snake.size(); i++) {
                Point p = snake.get(i);
                g2.setColor(i == 0 ? SNAKE_HEAD_COLOR : SNAKE_BODY_COLOR);
                g2.fillOval(p.x * TILE + 2, p.y * TILE + 2, TILE - 4, TILE - 4);
            }

          // Écran Game Over
            if (gameOver) {
                g2.setColor(new Color(56, 36, 92, 175));
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 28));
                String msg = "GAME OVER";
                int msgW = g2.getFontMetrics().stringWidth(msg);
                g2.drawString(msg, (getWidth() - msgW) / 2, getHeight() / 2 - 10);

                g2.setFont(new Font("SansSerif", Font.PLAIN, 15));
                String sub = "Press SPACE or click Restart";
                int subW = g2.getFontMetrics().stringWidth(sub);
                g2.drawString(sub, (getWidth() - subW) / 2, getHeight() / 2 + 22);
            }

            g2.dispose();
        }
        @Override
        public void keyPressed(KeyEvent e) {
            int code = e.getKeyCode();
            if ((code == KeyEvent.VK_UP || code == KeyEvent.VK_W) && dy != 1) {
            nextDx = 0;
            nextDy = -1;
            } else if ((code == KeyEvent.VK_DOWN || code == KeyEvent.VK_S) && dy != -1) {
                nextDx = 0;
                nextDy = 1;
            } else if ((code == KeyEvent.VK_LEFT || code == KeyEvent.VK_A) && dx != 1) {
                nextDx = -1;
                nextDy = 0;
            } else if ((code == KeyEvent.VK_RIGHT || code == KeyEvent.VK_D) && dx != -1) {
                nextDx = 1;
                nextDy = 0;
            } else if (code == KeyEvent.VK_SPACE && gameOver) {
               resetGame();
            }
        }
        @Override
        public void keyTyped(KeyEvent e) {
        }
        @Override
        public void keyReleased(KeyEvent e) {
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SnakeGame().setVisible(true));
    }
}
