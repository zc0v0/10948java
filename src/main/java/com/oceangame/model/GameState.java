package com.oceangame.model;

public class GameState {
    public enum GamePhase {
        START,
        PLAYING,
        PAUSED,
        GAME_OVER,
        VICTORY
    }

    private GamePhase currentPhase;
    private int score;
    private int stage;
    private int lives;
    private int fishEatenThisLevel;
    private int fishToNextLevel;
    private int playerSizeLevel;
    private int maxSizeLevel;
    private int highScore;

    private static final int MAX_STAGES = 5;
    private static final int BASE_LIVES = 3;

    public GameState() {
        this.currentPhase = GamePhase.START;
        this.score = 0;
        this.stage = 1;
        this.lives = BASE_LIVES;
        this.fishEatenThisLevel = 0;
        this.fishToNextLevel = 3;
        this.playerSizeLevel = 1;
        this.maxSizeLevel = 10;
        this.highScore = 0;
    }

    public void reset() {
        this.currentPhase = GamePhase.START;
        this.score = 0;
        this.stage = 1;
        this.lives = BASE_LIVES;
        this.fishEatenThisLevel = 0;
        this.fishToNextLevel = 3;
        this.playerSizeLevel = 1;
    }

    public void startGame() {
        this.currentPhase = GamePhase.PLAYING;
    }

    public void pauseGame() {
        if (currentPhase == GamePhase.PLAYING) {
            currentPhase = GamePhase.PAUSED;
        }
    }

    public void resumeGame() {
        if (currentPhase == GamePhase.PAUSED) {
            currentPhase = GamePhase.PLAYING;
        }
    }

    public void gameOver() {
        currentPhase = GamePhase.GAME_OVER;
        if (score > highScore) {
            highScore = score;
        }
    }

    public void victory() {
        currentPhase = GamePhase.VICTORY;
        if (score > highScore) {
            highScore = score;
        }
    }

    public void addScore(int points) {
        this.score += points;
    }

    public void eatFish(int fishSizeLevel) {
        this.fishEatenThisLevel++;

        int basePoints = 10;
        int bonusPoints = fishSizeLevel * 5;
        addScore(basePoints + bonusPoints);

        if (fishEatenThisLevel >= fishToNextLevel && playerSizeLevel < maxSizeLevel) {
            levelUp();
        }
    }

    public void levelUp() {
        playerSizeLevel++;
        fishEatenThisLevel = 0;
        fishToNextLevel = 3 + (playerSizeLevel - 1);

        if (playerSizeLevel > 2 && stage < MAX_STAGES) {
            stage++;
        }

        addScore(100 * playerSizeLevel);
    }

    public void loseLife() {
        lives--;
        if (lives <= 0) {
            gameOver();
        }
    }

    public GamePhase getCurrentPhase() {
        return currentPhase;
    }

    public void setCurrentPhase(GamePhase currentPhase) {
        this.currentPhase = currentPhase;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getStage() {
        return stage;
    }

    public void setStage(int stage) {
        this.stage = stage;
    }

    public int getLives() {
        return lives;
    }

    public void setLives(int lives) {
        this.lives = lives;
    }

    public int getFishEatenThisLevel() {
        return fishEatenThisLevel;
    }

    public void setFishEatenThisLevel(int fishEatenThisLevel) {
        this.fishEatenThisLevel = fishEatenThisLevel;
    }

    public int getFishToNextLevel() {
        return fishToNextLevel;
    }

    public void setFishToNextLevel(int fishToNextLevel) {
        this.fishToNextLevel = fishToNextLevel;
    }

    public int getPlayerSizeLevel() {
        return playerSizeLevel;
    }

    public void setPlayerSizeLevel(int playerSizeLevel) {
        this.playerSizeLevel = playerSizeLevel;
    }

    public int getMaxSizeLevel() {
        return maxSizeLevel;
    }

    public int getHighScore() {
        return highScore;
    }

    public void setHighScore(int highScore) {
        this.highScore = highScore;
    }

    public int getMaxStages() {
        return MAX_STAGES;
    }

    public boolean isPlaying() {
        return currentPhase == GamePhase.PLAYING;
    }

    public boolean isGameOver() {
        return currentPhase == GamePhase.GAME_OVER;
    }

    public boolean isVictory() {
        return currentPhase == GamePhase.VICTORY;
    }

    public boolean isPaused() {
        return currentPhase == GamePhase.PAUSED;
    }

    public boolean isStart() {
        return currentPhase == GamePhase.START;
    }
}