package com.oceangame.view;

import com.oceangame.model.*;
import com.oceangame.util.CollisionDetector;
import com.oceangame.util.FishSpawner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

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

    private JPanel startPanel;
    private JPanel pausePanel;
    private JPanel gameOverPanel;
    private JPanel victoryPanel;
    private JPanel controlPanel;

    private Font chineseFont;
    private Font titleFont;
    private Font buttonFont;

    public GamePanel() {
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.setBackground(Color.CYAN);
        this.setFocusable(true);
        this.setLayout(null);

        initializeFonts();

        oceanColor1 = new Color(0, 100, 180);
        oceanColor2 = new Color(0, 50, 120);
        waveOffset = 0;

        initializeGame();
        createUIComponents();

        this.addKeyListener(this);
        this.addMouseListener(this);
        this.addMouseMotionListener(this);

        timer = new Timer(DELAY, this);
        timer.start();
    }

    private void initializeFonts() {
        try {
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            String[] fontNames = ge.getAvailableFontFamilyNames();

            String preferredFont = "微软雅黑";
            boolean fontFound = false;
            for (String name : fontNames) {
                if (name.equals(preferredFont)) {
                    fontFound = true;
                    break;
                }
            }

            if (!fontFound) {
                for (String name : fontNames) {
                    if (name.contains("微软雅黑") || name.contains("SimHei") || 
                        name.contains("宋体") || name.contains("SimSun")) {
                        preferredFont = name;
                        fontFound = true;
                        break;
                    }
                }
            }

            if (!fontFound) {
                preferredFont = "Dialog";
            }

            chineseFont = new Font(preferredFont, Font.PLAIN, 16);
            titleFont = new Font(preferredFont, Font.BOLD, 48);
            buttonFont = new Font(preferredFont, Font.BOLD, 18);

            UIManager.put("Button.font", buttonFont);
            UIManager.put("Label.font", chineseFont);
            UIManager.put("TextField.font", chineseFont);

        } catch (Exception e) {
            chineseFont = new Font("Dialog", Font.PLAIN, 16);
            titleFont = new Font("Dialog", Font.BOLD, 48);
            buttonFont = new Font("Dialog", Font.BOLD, 18);
        }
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

    private void createUIComponents() {
        createStartPanel();
        createPausePanel();
        createGameOverPanel();
        createVictoryPanel();
        createControlPanel();

        showPanel(startPanel);
    }

    private void createStartPanel() {
        startPanel = new JPanel();
        startPanel.setLayout(new BorderLayout());
        startPanel.setBounds(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        startPanel.setOpaque(false);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("海洋成长冒险");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(new Color(100, 200, 255));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPanel.add(titleLabel, gbc);

        JTextArea instructionsArea = new JTextArea();
        instructionsArea.setFont(chineseFont);
        instructionsArea.setForeground(Color.WHITE);
        instructionsArea.setBackground(new Color(0, 0, 0, 100));
        instructionsArea.setEditable(false);
        instructionsArea.setLineWrap(true);
        instructionsArea.setWrapStyleWord(true);
        instructionsArea.setBorder(new EmptyBorder(15, 20, 15, 20));
        instructionsArea.setText(
            "游戏说明：\n\n" +
            "控制方式：\n" +
            "  - 方向键 或 WASD：移动\n" +
            "  - 鼠标点击/拖动：移动到目标位置\n" +
            "  - P 键：暂停/继续\n\n" +
            "游戏目标：\n" +
            "  - 吃掉比自己小的鱼来成长\n" +
            "  - 躲避比自己大的鱼、水母和鲨鱼\n" +
            "  - 达到最高等级即可获胜！"
        );
        instructionsArea.setPreferredSize(new Dimension(500, 280));
        contentPanel.add(instructionsArea, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 30, 20));

        JButton startButton = createStyledButton("开始游戏", 
            new Color(34, 139, 34), 
            new Color(0, 100, 0));
        startButton.addActionListener(e -> startGame());
        buttonPanel.add(startButton);

        JButton helpButton = createStyledButton("操作说明", 
            new Color(65, 105, 225), 
            new Color(30, 60, 150));
        helpButton.addActionListener(e -> showHelpDialog());
        buttonPanel.add(helpButton);

        contentPanel.add(buttonPanel, gbc);

        startPanel.add(contentPanel, BorderLayout.CENTER);
        this.add(startPanel);
    }

    private void createPausePanel() {
        pausePanel = new JPanel();
        pausePanel.setLayout(new BorderLayout());
        pausePanel.setBounds(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        pausePanel.setOpaque(false);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel pauseLabel = new JLabel("游戏暂停");
        pauseLabel.setFont(titleFont);
        pauseLabel.setForeground(Color.YELLOW);
        pauseLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPanel.add(pauseLabel, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 20));

        JButton resumeButton = createStyledButton("继续游戏", 
            new Color(34, 139, 34), 
            new Color(0, 100, 0));
        resumeButton.addActionListener(e -> resumeGame());
        buttonPanel.add(resumeButton);

        JButton restartButton = createStyledButton("重新开始", 
            new Color(255, 140, 0), 
            new Color(200, 100, 0));
        restartButton.addActionListener(e -> restartGame());
        buttonPanel.add(restartButton);

        JButton exitButton = createStyledButton("退出游戏", 
            new Color(220, 20, 60), 
            new Color(150, 0, 30));
        exitButton.addActionListener(e -> System.exit(0));
        buttonPanel.add(exitButton);

        contentPanel.add(buttonPanel, gbc);

        pausePanel.add(contentPanel, BorderLayout.CENTER);
        this.add(pausePanel);
    }

    private void createGameOverPanel() {
        gameOverPanel = new JPanel();
        gameOverPanel.setLayout(new BorderLayout());
        gameOverPanel.setBounds(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        gameOverPanel.setOpaque(false);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("游戏结束");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(Color.RED);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPanel.add(titleLabel, gbc);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(0, 1, 10, 10));
        infoPanel.setOpaque(false);

        JLabel scoreLabel = new JLabel("最终分数: 0", SwingConstants.CENTER);
        scoreLabel.setName("scoreLabel");
        scoreLabel.setFont(new Font(chineseFont.getName(), Font.BOLD, 24));
        scoreLabel.setForeground(Color.WHITE);
        infoPanel.add(scoreLabel);

        JLabel levelLabel = new JLabel("达到等级: 0", SwingConstants.CENTER);
        levelLabel.setName("levelLabel");
        levelLabel.setFont(new Font(chineseFont.getName(), Font.BOLD, 20));
        levelLabel.setForeground(Color.LIGHT_GRAY);
        infoPanel.add(levelLabel);

        contentPanel.add(infoPanel, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 20));

        JButton restartButton = createStyledButton("重新开始", 
            new Color(34, 139, 34), 
            new Color(0, 100, 0));
        restartButton.addActionListener(e -> restartGame());
        buttonPanel.add(restartButton);

        JButton exitButton = createStyledButton("退出游戏", 
            new Color(220, 20, 60), 
            new Color(150, 0, 30));
        exitButton.addActionListener(e -> System.exit(0));
        buttonPanel.add(exitButton);

        contentPanel.add(buttonPanel, gbc);

        gameOverPanel.add(contentPanel, BorderLayout.CENTER);
        this.add(gameOverPanel);
    }

    private void createVictoryPanel() {
        victoryPanel = new JPanel();
        victoryPanel.setLayout(new BorderLayout());
        victoryPanel.setBounds(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        victoryPanel.setOpaque(false);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new GridBagLayout());
        contentPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.CENTER;

        JLabel titleLabel = new JLabel("恭喜你胜利了！");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(Color.YELLOW);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        contentPanel.add(titleLabel, gbc);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new GridLayout(0, 1, 10, 10));
        infoPanel.setOpaque(false);

        JLabel scoreLabel = new JLabel("最终分数: 0", SwingConstants.CENTER);
        scoreLabel.setName("scoreLabel");
        scoreLabel.setFont(new Font(chineseFont.getName(), Font.BOLD, 24));
        scoreLabel.setForeground(Color.WHITE);
        infoPanel.add(scoreLabel);

        JLabel highScoreLabel = new JLabel("", SwingConstants.CENTER);
        highScoreLabel.setName("highScoreLabel");
        highScoreLabel.setFont(new Font(chineseFont.getName(), Font.BOLD, 20));
        highScoreLabel.setForeground(Color.GREEN);
        infoPanel.add(highScoreLabel);

        contentPanel.add(infoPanel, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 25, 20));

        JButton restartButton = createStyledButton("再玩一次", 
            new Color(34, 139, 34), 
            new Color(0, 100, 0));
        restartButton.addActionListener(e -> restartGame());
        buttonPanel.add(restartButton);

        JButton exitButton = createStyledButton("退出游戏", 
            new Color(220, 20, 60), 
            new Color(150, 0, 30));
        exitButton.addActionListener(e -> System.exit(0));
        buttonPanel.add(exitButton);

        contentPanel.add(buttonPanel, gbc);

        victoryPanel.add(contentPanel, BorderLayout.CENTER);
        this.add(victoryPanel);
    }

    private void createControlPanel() {
        controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 5));
        controlPanel.setBounds(PANEL_WIDTH / 2 - 150, PANEL_HEIGHT - 60, 300, 50);
        controlPanel.setOpaque(false);

        JButton pauseButton = createStyledButton("暂停", 
            new Color(255, 165, 0), 
            new Color(200, 120, 0));
        pauseButton.setPreferredSize(new Dimension(100, 35));
        pauseButton.addActionListener(e -> togglePause());
        controlPanel.add(pauseButton);

        JButton helpButton = createStyledButton("帮助", 
            new Color(65, 105, 225), 
            new Color(30, 60, 150));
        helpButton.setPreferredSize(new Dimension(100, 35));
        helpButton.addActionListener(e -> showHelpDialog());
        controlPanel.add(helpButton);

        this.add(controlPanel);
        controlPanel.setVisible(false);
    }

    private JButton createStyledButton(String text, Color bgColor, Color hoverColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2d.setColor(hoverColor.darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(hoverColor);
                } else {
                    g2d.setColor(bgColor);
                }

                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                g2d.setColor(bgColor.brighter());
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 14, 14);

                g2d.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(buttonFont);
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setPreferredSize(new Dimension(140, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void showPanel(JPanel panel) {
        if (startPanel != null) startPanel.setVisible(false);
        if (pausePanel != null) pausePanel.setVisible(false);
        if (gameOverPanel != null) gameOverPanel.setVisible(false);
        if (victoryPanel != null) victoryPanel.setVisible(false);
        if (controlPanel != null) controlPanel.setVisible(false);

        if (panel != null) {
            panel.setVisible(true);
            panel.requestFocusInWindow();
        }
    }

    private void startGame() {
        gameState.startGame();
        showPanel(null);
        if (controlPanel != null) controlPanel.setVisible(true);
        this.requestFocusInWindow();
    }

    private void togglePause() {
        if (gameState.isPlaying()) {
            gameState.pauseGame();
            showPanel(pausePanel);
        } else if (gameState.isPaused()) {
            resumeGame();
        }
    }

    private void resumeGame() {
        gameState.resumeGame();
        showPanel(null);
        if (controlPanel != null) controlPanel.setVisible(true);
        this.requestFocusInWindow();
    }

    private void showGameOverPanel() {
        updateGameOverPanelInfo();
        showPanel(gameOverPanel);
    }

    private void showVictoryPanel() {
        updateVictoryPanelInfo();
        showPanel(victoryPanel);
    }

    private void updateGameOverPanelInfo() {
        for (Component comp : gameOverPanel.getComponents()) {
            if (comp instanceof JPanel) {
                for (Component innerComp : ((JPanel) comp).getComponents()) {
                    if (innerComp instanceof JPanel) {
                        for (Component infoComp : ((JPanel) innerComp).getComponents()) {
                            if (infoComp instanceof JLabel) {
                                JLabel label = (JLabel) infoComp;
                                if ("scoreLabel".equals(label.getName())) {
                                    label.setText("最终分数: " + gameState.getScore());
                                } else if ("levelLabel".equals(label.getName())) {
                                    label.setText("达到等级: " + gameState.getPlayerSizeLevel());
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void updateVictoryPanelInfo() {
        for (Component comp : victoryPanel.getComponents()) {
            if (comp instanceof JPanel) {
                for (Component innerComp : ((JPanel) comp).getComponents()) {
                    if (innerComp instanceof JPanel) {
                        for (Component infoComp : ((JPanel) innerComp).getComponents()) {
                            if (infoComp instanceof JLabel) {
                                JLabel label = (JLabel) infoComp;
                                if ("scoreLabel".equals(label.getName())) {
                                    label.setText("最终分数: " + gameState.getScore());
                                } else if ("highScoreLabel".equals(label.getName())) {
                                    if (gameState.getScore() > gameState.getHighScore()) {
                                        label.setText("新纪录！");
                                    } else {
                                        label.setText("");
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void showHelpDialog() {
        JDialog helpDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "操作说明", true);
        helpDialog.setSize(450, 350);
        helpDialog.setLocationRelativeTo(this);
        helpDialog.setResizable(false);

        JPanel helpPanel = new JPanel();
        helpPanel.setLayout(new BorderLayout(10, 10));
        helpPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        helpPanel.setBackground(new Color(240, 248, 255));

        JLabel titleLabel = new JLabel("操作说明", SwingConstants.CENTER);
        titleLabel.setFont(new Font(chineseFont.getName(), Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 100, 180));
        helpPanel.add(titleLabel, BorderLayout.NORTH);

        JTextArea helpText = new JTextArea();
        helpText.setFont(chineseFont);
        helpText.setEditable(false);
        helpText.setLineWrap(true);
        helpText.setWrapStyleWord(true);
        helpText.setBackground(new Color(240, 248, 255));
        helpText.setBorder(new EmptyBorder(10, 10, 10, 10));
        helpText.setText(
            "键盘控制：\n" +
            "  - ↑ ↓ ← → 或 W A S D：移动小鱼\n" +
            "  - P 键：暂停/继续游戏\n" +
            "  - 空格键：开始/重新开始\n" +
            "  - ESC 键：退出游戏\n\n" +
            "鼠标控制：\n" +
            "  - 点击游戏区域：小鱼会游向点击位置\n" +
            "  - 拖动鼠标：小鱼会跟随鼠标移动\n\n" +
            "游戏提示：\n" +
            "  - 颜色较浅的鱼比你小，可以吃掉\n" +
            "  - 颜色较深的鱼比你大，需要躲避\n" +
            "  - 水母和鲨鱼无论大小都要躲避\n" +
            "  - 每吃3条鱼可以升级一次\n" +
            "  - 达到10级即可获得胜利！"
        );

        JScrollPane scrollPane = new JScrollPane(helpText);
        scrollPane.setBorder(null);
        helpPanel.add(scrollPane, BorderLayout.CENTER);

        JButton closeButton = createStyledButton("关闭", 
            new Color(65, 105, 225), 
            new Color(30, 60, 150));
        closeButton.setPreferredSize(new Dimension(100, 35));
        closeButton.addActionListener(e -> helpDialog.dispose());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        helpPanel.add(buttonPanel, BorderLayout.SOUTH);

        helpDialog.add(helpPanel);
        helpDialog.setVisible(true);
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
            timer.stop();
            SwingUtilities.invokeLater(this::showVictoryPanel);
        }

        if (gameState.isGameOver()) {
            timer.stop();
            SwingUtilities.invokeLater(this::showGameOverPanel);
        }
    }

    public void restartGame() {
        initializeGame();
        timer.start();
        gameState.startGame();
        showPanel(null);
        if (controlPanel != null) controlPanel.setVisible(true);
        this.requestFocusInWindow();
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

        if (!gameState.isStart()) {
            drawUI(g2d);
        }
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
        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.fillRoundRect(10, 10, 280, 130, 15, 15);

        g2d.setColor(new Color(100, 200, 255, 100));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawRoundRect(10, 10, 280, 130, 15, 15);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font(chineseFont.getName(), Font.BOLD, 18));
        g2d.drawString("分数: " + gameState.getScore(), 25, 40);
        g2d.drawString("等级: " + gameState.getPlayerSizeLevel() + "/" + player.getMaxSizeLevel(), 25, 68);

        g2d.setFont(new Font(chineseFont.getName(), Font.PLAIN, 14));
        g2d.setColor(Color.LIGHT_GRAY);
        g2d.drawString("阶段: " + gameState.getStage() + "/" + gameState.getMaxStages(), 25, 95);
        g2d.drawString("升级进度: " + player.getFishEaten() + "/" + player.getFishToEatPerLevel(), 25, 118);

        int progressBarWidth = 200;
        int progressBarHeight = 8;
        int progressX = 25;
        int progressY = 125;

        g2d.setColor(new Color(50, 50, 50, 150));
        g2d.fillRoundRect(progressX, progressY, progressBarWidth, progressBarHeight, 4, 4);

        double progress = (double) player.getFishEaten() / player.getFishToEatPerLevel();
        Color progressColor = progress >= 1.0 ? Color.GREEN : new Color(100, 200, 100);
        g2d.setColor(progressColor);
        g2d.fillRoundRect(progressX, progressY, (int) (progressBarWidth * progress), progressBarHeight, 4, 4);

        g2d.setColor(new Color(0, 0, 0, 120));
        g2d.fillRoundRect(PANEL_WIDTH - 160, 10, 150, 50, 15, 15);

        g2d.setColor(new Color(255, 100, 100, 100));
        g2d.drawRoundRect(PANEL_WIDTH - 160, 10, 150, 50, 15, 15);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font(chineseFont.getName(), Font.BOLD, 16));
        g2d.drawString("生命: ", PANEL_WIDTH - 150, 35);

        for (int i = 0; i < gameState.getLives(); i++) {
            int heartX = PANEL_WIDTH - 90 + i * 28;
            int heartY = 22;
            drawHeart(g2d, heartX, heartY, 20, 20);
        }
    }

    private void drawHeart(Graphics2D g2d, int x, int y, int width, int height) {
        g2d.setColor(Color.RED);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int[] xPoints = {
            x + width / 2,
            x + width,
            x + width,
            x + width / 2,
            x,
            x
        };
        int[] yPoints = {
            y + height * 3 / 4,
            y + height / 4,
            y,
            y + height / 2,
            y,
            y + height / 4
        };

        g2d.fillPolygon(xPoints, yPoints, 6);

        g2d.setColor(new Color(255, 150, 150));
        g2d.fillOval(x + 2, y + 2, width / 3, height / 3);
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();

        if (gameState.isStart() && key == KeyEvent.VK_SPACE) {
            startGame();
            return;
        }

        if ((gameState.isGameOver() || gameState.isVictory()) && key == KeyEvent.VK_SPACE) {
            restartGame();
            return;
        }

        if (key == KeyEvent.VK_P) {
            togglePause();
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