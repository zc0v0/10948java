package com.oceangame.view;

import javax.swing.*;

public class OceanAdventureGame extends JFrame {
    private static final String GAME_TITLE = "海洋成长冒险 - Ocean Adventure";
    private GamePanel gamePanel;

    public OceanAdventureGame() {
        setTitle(GAME_TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        gamePanel = new GamePanel();
        add(gamePanel);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        gamePanel.requestFocusInWindow();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new OceanAdventureGame();
        });
    }
}