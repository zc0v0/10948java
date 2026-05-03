package com.oceangame.util;

import com.oceangame.model.EnemyFish;
import com.oceangame.model.Jellyfish;
import com.oceangame.model.Shark;
import com.oceangame.model.PlayerFish;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FishSpawner {
    private static final Random random = new Random();

    private int screenWidth;
    private int screenHeight;
    private int playerLevel;
    private int gameStage;

    private int spawnTimer;
    private int baseSpawnInterval;
    private int maxEnemyCount;
    private int maxJellyfishCount;
    private int maxSharkCount;

    private List<EnemyFish> enemyFish;
    private List<Jellyfish> jellyfish;
    private List<Shark> sharks;

    private PlayerFish player;

    public enum SpawnType {
        SMALL_FISH,
        MEDIUM_FISH,
        LARGE_FISH,
        HUGE_FISH,
        JELLYFISH,
        SHARK
    }

    public FishSpawner(int screenWidth, int screenHeight) {
        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.playerLevel = 1;
        this.gameStage = 1;
        this.baseSpawnInterval = 60;
        this.maxEnemyCount = 8;
        this.maxJellyfishCount = 2;
        this.maxSharkCount = 1;
        this.spawnTimer = 0;

        this.enemyFish = new ArrayList<>();
        this.jellyfish = new ArrayList<>();
        this.sharks = new ArrayList<>();
    }

    public void setPlayer(PlayerFish player) {
        this.player = player;
        for (Shark shark : sharks) {
            shark.setPlayer(player);
        }
    }

    public void update(int playerLevel, int gameStage) {
        this.playerLevel = playerLevel;
        this.gameStage = gameStage;

        updateDifficulty();

        spawnTimer++;
        if (spawnTimer >= baseSpawnInterval) {
            spawnFish();
            spawnTimer = 0;
        }

        moveAllFish();
        removeOffScreenFish();
    }

    private void updateDifficulty() {
        switch (gameStage) {
            case 1:
                baseSpawnInterval = 70;
                maxEnemyCount = 6;
                maxJellyfishCount = 0;
                maxSharkCount = 0;
                break;
            case 2:
                baseSpawnInterval = 60;
                maxEnemyCount = 8;
                maxJellyfishCount = 1;
                maxSharkCount = 0;
                break;
            case 3:
                baseSpawnInterval = 50;
                maxEnemyCount = 10;
                maxJellyfishCount = 2;
                maxSharkCount = 1;
                break;
            case 4:
                baseSpawnInterval = 40;
                maxEnemyCount = 12;
                maxJellyfishCount = 3;
                maxSharkCount = 1;
                break;
            case 5:
                baseSpawnInterval = 30;
                maxEnemyCount = 15;
                maxJellyfishCount = 4;
                maxSharkCount = 2;
                break;
            default:
                baseSpawnInterval = 60;
                maxEnemyCount = 8;
                maxJellyfishCount = 2;
                maxSharkCount = 1;
                break;
        }
    }

    private void spawnFish() {
        SpawnType type = getRandomSpawnType();

        if (type == null) {
            return;
        }

        boolean spawnFromRight = random.nextBoolean();
        double spawnX = spawnFromRight ? screenWidth + 50 : -150;
        double spawnY = 50 + random.nextDouble() * (screenHeight - 150);

        switch (type) {
            case SMALL_FISH:
                if (enemyFish.size() < maxEnemyCount) {
                    EnemyFish smallFish = new EnemyFish(spawnX, spawnY,
                            EnemyFish.FishType.SMALL, screenWidth, screenHeight, spawnFromRight);
                    enemyFish.add(smallFish);
                }
                break;

            case MEDIUM_FISH:
                if (enemyFish.size() < maxEnemyCount) {
                    EnemyFish mediumFish = new EnemyFish(spawnX, spawnY,
                            EnemyFish.FishType.MEDIUM, screenWidth, screenHeight, spawnFromRight);
                    enemyFish.add(mediumFish);
                }
                break;

            case LARGE_FISH:
                if (enemyFish.size() < maxEnemyCount) {
                    EnemyFish largeFish = new EnemyFish(spawnX, spawnY,
                            EnemyFish.FishType.LARGE, screenWidth, screenHeight, spawnFromRight);
                    enemyFish.add(largeFish);
                }
                break;

            case HUGE_FISH:
                if (enemyFish.size() < maxEnemyCount) {
                    EnemyFish hugeFish = new EnemyFish(spawnX, spawnY,
                            EnemyFish.FishType.HUGE, screenWidth, screenHeight, spawnFromRight);
                    enemyFish.add(hugeFish);
                }
                break;

            case JELLYFISH:
                if (jellyfish.size() < maxJellyfishCount) {
                    Jellyfish jelly = new Jellyfish(spawnX, spawnY, screenWidth, screenHeight);
                    jellyfish.add(jelly);
                }
                break;

            case SHARK:
                if (sharks.size() < maxSharkCount) {
                    Shark shark = new Shark(spawnX, spawnY, screenWidth, screenHeight, player);
                    sharks.add(shark);
                }
                break;
        }
    }

    private SpawnType getRandomSpawnType() {
        double randomValue = random.nextDouble();
        double cumulative = 0.0;

        double[] probabilities = getSpawnProbabilities();

        cumulative += probabilities[0];
        if (randomValue < cumulative && enemyFish.size() < maxEnemyCount) {
            return SpawnType.SMALL_FISH;
        }

        cumulative += probabilities[1];
        if (randomValue < cumulative && enemyFish.size() < maxEnemyCount) {
            return SpawnType.MEDIUM_FISH;
        }

        cumulative += probabilities[2];
        if (randomValue < cumulative && enemyFish.size() < maxEnemyCount) {
            return SpawnType.LARGE_FISH;
        }

        cumulative += probabilities[3];
        if (randomValue < cumulative && enemyFish.size() < maxEnemyCount) {
            return SpawnType.HUGE_FISH;
        }

        cumulative += probabilities[4];
        if (randomValue < cumulative && jellyfish.size() < maxJellyfishCount) {
            return SpawnType.JELLYFISH;
        }

        cumulative += probabilities[5];
        if (randomValue < cumulative && sharks.size() < maxSharkCount) {
            return SpawnType.SHARK;
        }

        return null;
    }

    private double[] getSpawnProbabilities() {
        double smallChance, mediumChance, largeChance, hugeChance, jellyfishChance, sharkChance;

        switch (playerLevel) {
            case 1:
            case 2:
                smallChance = 0.60;
                mediumChance = 0.25;
                largeChance = 0.10;
                hugeChance = 0.00;
                jellyfishChance = 0.03;
                sharkChance = 0.02;
                break;
            case 3:
            case 4:
                smallChance = 0.45;
                mediumChance = 0.30;
                largeChance = 0.15;
                hugeChance = 0.03;
                jellyfishChance = 0.04;
                sharkChance = 0.03;
                break;
            case 5:
            case 6:
                smallChance = 0.35;
                mediumChance = 0.30;
                largeChance = 0.20;
                hugeChance = 0.06;
                jellyfishChance = 0.05;
                sharkChance = 0.04;
                break;
            case 7:
            case 8:
                smallChance = 0.25;
                mediumChance = 0.30;
                largeChance = 0.25;
                hugeChance = 0.10;
                jellyfishChance = 0.05;
                sharkChance = 0.05;
                break;
            case 9:
            case 10:
                smallChance = 0.20;
                mediumChance = 0.25;
                largeChance = 0.25;
                hugeChance = 0.15;
                jellyfishChance = 0.07;
                sharkChance = 0.08;
                break;
            default:
                smallChance = 0.40;
                mediumChance = 0.30;
                largeChance = 0.15;
                hugeChance = 0.05;
                jellyfishChance = 0.05;
                sharkChance = 0.05;
                break;
        }

        if (gameStage < 2) {
            jellyfishChance = 0.0;
        }
        if (gameStage < 3) {
            sharkChance = 0.0;
        }

        return new double[]{smallChance, mediumChance, largeChance, hugeChance, jellyfishChance, sharkChance};
    }

    private void moveAllFish() {
        for (EnemyFish fish : enemyFish) {
            fish.move();
        }
        for (Jellyfish jelly : jellyfish) {
            jelly.move();
        }
        for (Shark shark : sharks) {
            shark.move();
        }
    }

    private void removeOffScreenFish() {
        List<EnemyFish> toRemoveEnemy = new ArrayList<>();
        for (EnemyFish fish : enemyFish) {
            if (fish.isOffScreen()) {
                toRemoveEnemy.add(fish);
            }
        }
        enemyFish.removeAll(toRemoveEnemy);

        List<Jellyfish> toRemoveJelly = new ArrayList<>();
        for (Jellyfish jelly : jellyfish) {
            if (jelly.isOffScreen()) {
                toRemoveJelly.add(jelly);
            }
        }
        jellyfish.removeAll(toRemoveJelly);

        List<Shark> toRemoveShark = new ArrayList<>();
        for (Shark shark : sharks) {
            if (shark.isOffScreen()) {
                toRemoveShark.add(shark);
            }
        }
        sharks.removeAll(toRemoveShark);
    }

    public List<EnemyFish> getEnemyFish() {
        return enemyFish;
    }

    public List<Jellyfish> getJellyfish() {
        return jellyfish;
    }

    public List<Shark> getSharks() {
        return sharks;
    }

    public void removeEnemyFish(EnemyFish fish) {
        enemyFish.remove(fish);
    }

    public void removeJellyfish(Jellyfish jelly) {
        jellyfish.remove(jelly);
    }

    public void removeShark(Shark shark) {
        sharks.remove(shark);
    }

    public void clearAll() {
        enemyFish.clear();
        jellyfish.clear();
        sharks.clear();
    }

    public void reset() {
        clearAll();
        spawnTimer = 0;
        playerLevel = 1;
        gameStage = 1;
    }
}