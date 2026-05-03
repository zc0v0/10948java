package com.oceangame.view;

import com.oceangame.model.*;
import com.oceangame.util.CollisionDetector;
import com.oceangame.util.FishSpawner;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;

public class GamePanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {
    private static final int PANEL_WIDTH = 1200;
    private static final int PANEL_HEIGHT = 700;
    private static final int DELAY = 16;

    private Timer timer;
    private PlayerFish player;
    private GameState gameState;
    private FishSpawner fishSpawner;

    private boolean upPressed;
    private boolean downPressed;
    private boolean leftPressed;
    private boolean rightPressed;

    private int mouseX;
    private int mouseY;
    private boolean mouseControl;

    private Color oceanColor1;
    private Color oceanColor2;
    private int waveOffset;

    public GamePanel() {
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.setBackground(Color.CYAN);
        this.setFocusable(true);
        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);

        oceanColor1 = new Color(0, 100, 180);
        oceanColor2 = new Color(0, 50, 120);
        waveOffset = 0;

        initializeGame();

        timer = new Timer(DELAY, this);
        timer.start();
    }

    private void initializeGame() {
        player = new PlayerFish(PANEL_WIDTH / 2, PANEL_HEIGHT / 2);
        gameState = new GameState();
        fishSpawner = new FishSpawner(PANEL_WIDTH, PANEL_HEIGHT);
        fishSpawner.setPlayer(player);

        upPressed = false;
        downPressed = false;
        leftPressed = false;
        rightPressed = false;
        mouseControl = false;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (gameState.isPlaying()) {
            updateGame();
        }
        waveOffset++;
        if (waveOffset > 1000) {
            waveOffset = 0;
        }
        repaint();
    }

    private void updateGame() {
        movePlayer();
        CollisionDetector.constrainToBounds(player, PANEL_WIDTH, PANEL_HEIGHT);
        player.move();
        fishSpawner.update(player.getSizeLevel(), gameState.getStage());
        checkCollisions();
        updateGameState();
    }

    private void movePlayer() {
        if (mouseControl) {
            player.moveTowards(mouseX, mouseY);
        } else {
            if (upPressed) {
                player.moveUp();
            }
            if (downPressed) {
                player.moveDown();
            }
            if (leftPressed) {
                player.moveLeft();
            }
            if (rightPressed) {
                player.moveRight();
            }
        }
    }

    private void checkCollisions() {
        for (int i = fishSpawner.getEnemyFish().size() - 1; i >= 0; i--) {
            EnemyFish enemy = fishSpawner.getEnemyFish().get(i);
            CollisionDetector.CollisionResult result = CollisionDetector.checkAdvancedCollision(player, enemy);

            if (result == CollisionDetector.CollisionResult.EAT) {
                player.eatFish(enemy.getSizeLevel());
                gameState.eatFish(enemy.getSizeLevel());
                fishSpawner.removeEnemyFish(enemy);
            } else if (result == CollisionDetector.CollisionResult.BE_EATEN) {
                handlePlayerHit();
            }
        }

        for (int i = fishSpawner.getJellyfish().size() - 1; i >= 0; i--) {
            Jellyfish jelly = fishSpawner.getJellyfish().get(i);
            CollisionDetector.CollisionResult result = CollisionDetector.checkAdvancedCollision(player, jelly);

            if (result == CollisionDetector.CollisionResult.HIT_JELLYFISH) {
                handlePlayerHit();
            }
        }

        for (int i = fishSpawner.getSharks().size() - 1; i >= 0; i--) {
            Shark shark = fishSpawner.getSharks().get(i);
            CollisionDetector.CollisionResult result = CollisionDetector.checkAdvancedCollision(player, shark);

            if (result == CollisionDetector.CollisionResult.HIT_SHARK) {
                handlePlayerHit();
            }
        }
    }

    private void handlePlayerHit() {
        gameState.loseLife();
        player.makeInvincible(120);
        player.setPosition(PANEL_WIDTH / 2, PANEL_HEIGHT / 2);
        mouseControl = false;
    }

    private void updateGameState() {
        gameState.setPlayerSizeLevel(player.getSizeLevel());
        gameState.setFishEatenThisLevel(player.getFishEaten());

        if (player.getSizeLevel() >= player.getMaxSizeLevel()) {
            gameState.victory();
        }

        if (gameState.isGameOver() || gameState.isVictory()) {
            timer.stop();
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        drawOceanBackground(g2d);
        drawDecorations(g2d);

        if (gameState.isPlaying() || gameState.isPaused()) {
            fishSpawner.getEnemyFish().forEach(fish -> fish.draw(g2d));
            fishSpawner.getJellyfish().forEach(jelly -> jelly.draw(g2d));
            fishSpawner.getSharks().forEach(shark -> shark.draw(g2d));
            player.draw(g2d);
        }

        drawUI(g2d);
        drawGameOverOrVictory(g2d);
        drawStartScreen(g2d);
    }

    private void drawOceanBackground(Graphics2D g2d) {
        GradientPaint gradient = new GradientPaint(0, 0, oceanColor1, 0, PANEL_HEIGHT, oceanColor2);
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);

        g2d.setColor(new Color(0, 120, 200, 50));
        for (int i = 0; i < 5; i++) {
            double waveY = PANEL_HEIGHT * (0.2 + i * 0.15);
            for (int x = 0; x < PANEL_WIDTH; x += 20) {
                double y = waveY + Math.sin((x + waveOffset) * 0.02) * 10;
                g2d.fillOval(x, (int) y, 3, 2);
            }
        }
    }

    private void drawDecorations(Graphics2D g2d) {
        g2d.setColor(new Color(34, 139, 34, 150));
        for (int i = 0; i < 8; i++) {
            int x = i * 160 + 50;
            int height = 80 + (int) (Math.sin(i * 1.5) * 30);
            int width = 30 + (int) (Math.cos(i * 2.3) * 10);

            g2d.fillRect(x, PANEL_HEIGHT - height, width, height);

            g2d.setColor(new Color(0, 100, 0, 120));
            g2d.fillRect(x + 5, PANEL_HEIGHT - height + 10, width / 2, 15);
            g2d.fillRect(x + 2, PANEL_HEIGHT - height + 35, width / 2 + 5, 12);

            g2d.setColor(new Color(34, 139, 34, 150));
        }

        g2d.setColor(new Color(139, 69, 19, 180));
        g2d.fillRect(0, PANEL_HEIGHT - 30, PANEL_WIDTH, 30);

        g2d.setColor(new Color(160, 82, 45, 150));
        for (int x = 0; x < PANEL_WIDTH; x += 60) {
            g2d.fillOval(x, PANEL_HEIGHT - 35, 20, 15);
        }
    }

    private void drawUI(Graphics2D g2d) {
        if (gameState.isStart()) {
            return;
        }

        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillRect(10, 10, 280, 120);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        g2d.drawString("分数: " + gameState.getScore(), 25, 40);
        g2d.drawString("等级: " + gameState.getPlayerSizeLevel() + "/" + player.getMaxSizeLevel(), 25, 65);

        g2d.setFont(new Font("Arial", Font.PLAIN, 14));
        g2d.drawString("阶段: " + gameState.getStage() + "/" + gameState.getMaxStages(), 25, 90);
        g2d.drawString("升级进度: " + player.getFishEaten() + "/" + player.getFishToEatPerLevel(), 25, 110);

        g2d.setColor(new Color(0, 0, 0, 100));
        g2d.fillRect(PANEL_WIDTH - 150, 10, 140, 40);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 16));
        g2d.drawString("生命: ", PANEL_WIDTH - 140, 35);

        g2d.setColor(Color.RED);
        for (int i = 0; i < gameState.getLives(); i++) {
            g2d.fillOval(PANEL_WIDTH - 80 + i * 25, 22, 18, 18);
        }

        if (gameState.isPaused()) {
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.fillRect(PANEL_WIDTH / 2 - 100, PANEL_HEIGHT / 2 - 50, 200, 100);

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 36));
            g2d.drawString("暂停", PANEL_WIDTH / 2 - 50, PANEL_HEIGHT / 2 + 10);

            g2d.setFont(new Font("Arial", Font.PLAIN, 16));
            g2d.drawString("按 P 键继续", PANEL_WIDTH / 2 - 70, PANEL_HEIGHT / 2 + 45);
        }
    }

    private void drawGameOverOrVictory(Graphics2D g2d) {
        if (gameState.isGameOver() || gameState.isVictory()) {
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);

            String title;
            Color titleColor;

            if (gameState.isVictory()) {
                title = "恭喜你胜利了！";
                titleColor = Color.YELLOW;
            } else {
                title = "游戏结束";
                titleColor = Color.RED;
            }

            g2d.setColor(titleColor);
            g2d.setFont(new Font("Arial", Font.BOLD, 48));
            FontMetrics fm = g2d.getFontMetrics();
            int titleWidth = fm.stringWidth(title);
            g2d.drawString(title, (PANEL_WIDTH - titleWidth) / 2, PANEL_HEIGHT / 2 - 60);

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 24));
            String scoreText = "最终分数: " + gameState.getScore();
            int scoreWidth = g2d.getFontMetrics().stringWidth(scoreText);
            g2d.drawString(scoreText, (PANEL_WIDTH - scoreWidth) / 2, PANEL_HEIGHT / 2);

            String levelText = "达到等级: " + gameState.getPlayerSizeLevel();
            int levelWidth = g2d.getFontMetrics().stringWidth(levelText);
            g2d.drawString(levelText, (PANEL_WIDTH - levelWidth) / 2, PANEL_HEIGHT / 2 + 40);

            if (gameState.getScore() > gameState.getHighScore()) {
                g2d.setColor(Color.GREEN);
                String highScoreText = "新纪录！";
                int highScoreWidth = g2d.getFontMetrics().stringWidth(highScoreText);
                g2d.drawString(highScoreText, (PANEL_WIDTH - highScoreWidth) / 2, PANEL_HEIGHT / 2 + 80);
            }

            g2d.setColor(Color.LIGHT_GRAY);
            g2d.setFont(new Font("Arial", Font.PLAIN, 18));
            String restartText = "按空格键重新开始，或按 ESC 退出";
            int restartWidth = g2d.getFontMetrics().stringWidth(restartText);
            g2d.drawString(restartText, (PANEL_WIDTH - restartWidth) / 2, PANEL_HEIGHT / 2 + 130);
        }
    }

    private void drawStartScreen(Graphics2D g2d) {
        if (!gameState.isStart()) {
            return;
        }

        g2d.setColor(new Color(0, 0, 0, 150));
        g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);

        g2d.setColor(new Color(100, 200, 255));
        g2d.setFont(new Font("Arial", Font.BOLD, 56));
        String title = "海洋成长冒险";
        FontMetrics fm = g2d.getFontMetrics();
        int titleWidth = fm.stringWidth(title);
        g2d.drawString(title, (PANEL_WIDTH - titleWidth) / 2, PANEL_HEIGHT / 2 - 120);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.PLAIN, 20));

        String[] instructions = {
            "游戏说明：",
            "",
            "控制方式：",
            "  - 方向键 或 WASD：移动",
            "  - 鼠标点击/拖动：移动到目标位置",
            "  - P 键：暂停/继续",
            "",
            "游戏目标：",
            "  - 吃掉比自己小的鱼来成长",
            "  - 躲避比自己大的鱼、水母和鲨鱼",
            "  - 达到最高等级即可获胜！",
            "",
            "按空格键开始游戏"
        };

        int yOffset = PANEL_HEIGHT / 2 - 60;
        for (String line : instructions) {
            int lineWidth = g2d.getFontMetrics().stringWidth(line);
            g2d.drawString(line, (PANEL_WIDTH - lineWidth) / 2, yOffset);
            yOffset += 30;
        }
    }

    public void restartGame() {
        initializeGame();
        timer.start();
        gameState.startGame();
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (gameState.isStart() && key == KeyEvent.VK_SPACE) {
            gameState.startGame();
            return;
        }

        if ((gameState.isGameOver() || gameState.isVictory()) && key == KeyEvent.VK_SPACE) {
            restartGame();
            return;
        }

        if (key == KeyEvent.VK_P || key == KeyEvent.VK_SPACE) {
            if (gameState.isPlaying()) {
                gameState.pauseGame();
            } else if (gameState.isPaused()) {
                gameState.resumeGame();
            }
            return;
        }

        if (key == KeyEvent.VK_ESCAPE) {
            System.exit(0);
        }

        if (gameState.isPlaying()) {
            switch (key) {
                case KeyEvent.VK_UP:
                case KeyEvent.VK_W:
                    upPressed = true;
                    mouseControl = false;
                    break;
                case KeyEvent.VK_DOWN:
                case KeyEvent.VK_S:
                    downPressed = true;
                    mouseControl = false;
                    break;
                case KeyEvent.VK_LEFT:
                case KeyEvent.VK_A:
                    leftPressed = true;
                    mouseControl = false;
                    break;
                case KeyEvent.VK_RIGHT:
                case KeyEvent.VK_D:
                    rightPressed = true;
                    mouseControl = false;
                    break;
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();

        switch (key) {
            case KeyEvent.VK_UP:
            case KeyEvent.VK_W:
                upPressed = false;
                break;
            case KeyEvent.VK_DOWN:
            case KeyEvent.VK_S:
                downPressed = false;
                break;
            case KeyEvent.VK_LEFT:
            case KeyEvent.VK_A:
                leftPressed = false;
                break;
            case KeyEvent.VK_RIGHT:
            case KeyEvent.VK_D:
                rightPressed = false;
                break;
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (gameState.isPlaying()) {
            mouseX = e.getX();
            mouseY = e.getY();
            mouseControl = true;
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (gameState.isPlaying()) {
            mouseX = e.getX();
            mouseY = e.getY();
            mouseControl = true;
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
    }
}