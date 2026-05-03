package com.oceangame.util;

import com.oceangame.model.BaseFish;
import com.oceangame.model.PlayerFish;
import com.oceangame.model.Jellyfish;
import com.oceangame.model.Shark;

import java.awt.Rectangle;

public class CollisionDetector {
    private static final double COLLISION_PADDING = 0.1;

    public enum CollisionResult {
        EAT,
        BE_EATEN,
        HIT_JELLYFISH,
        HIT_SHARK,
        NONE
    }

    public static CollisionResult checkCollision(PlayerFish player, BaseFish other) {
        if (player.isInvincible()) {
            return CollisionResult.NONE;
        }

        Rectangle playerBounds = getPaddedBounds(player);
        Rectangle otherBounds = getPaddedBounds(other);

        if (!playerBounds.intersects(otherBounds)) {
            return CollisionResult.NONE;
        }

        if (other instanceof Jellyfish) {
            return CollisionResult.HIT_JELLYFISH;
        }

        if (other instanceof Shark) {
            return CollisionResult.HIT_SHARK;
        }

        int playerLevel = player.getSizeLevel();
        int otherLevel = other.getSizeLevel();

        if (otherLevel < playerLevel) {
            return CollisionResult.EAT;
        } else if (otherLevel > playerLevel) {
            return CollisionResult.BE_EATEN;
        } else {
            return CollisionResult.NONE;
        }
    }

    private static Rectangle getPaddedBounds(BaseFish fish) {
        double paddingX = fish.getWidth() * COLLISION_PADDING;
        double paddingY = fish.getHeight() * COLLISION_PADDING;

        int x = (int) (fish.getX() + paddingX);
        int y = (int) (fish.getY() + paddingY);
        int width = (int) (fish.getWidth() - 2 * paddingX);
        int height = (int) (fish.getHeight() - 2 * paddingY);

        return new Rectangle(x, y, width, height);
    }

    public static boolean checkCircleCollision(BaseFish fish1, BaseFish fish2) {
        double centerX1 = fish1.getX() + fish1.getWidth() / 2;
        double centerY1 = fish1.getY() + fish1.getHeight() / 2;
        double radius1 = Math.max(fish1.getWidth(), fish1.getHeight()) / 2 * (1 - COLLISION_PADDING);

        double centerX2 = fish2.getX() + fish2.getWidth() / 2;
        double centerY2 = fish2.getY() + fish2.getHeight() / 2;
        double radius2 = Math.max(fish2.getWidth(), fish2.getHeight()) / 2 * (1 - COLLISION_PADDING);

        double dx = centerX1 - centerX2;
        double dy = centerY1 - centerY2;
        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance < (radius1 + radius2);
    }

    public static CollisionResult checkAdvancedCollision(PlayerFish player, BaseFish other) {
        if (player.isInvincible()) {
            return CollisionResult.NONE;
        }

        if (!checkCircleCollision(player, other)) {
            return CollisionResult.NONE;
        }

        Rectangle playerRect = getPaddedBounds(player);
        Rectangle otherRect = getPaddedBounds(other);

        if (!playerRect.intersects(otherRect)) {
            return CollisionResult.NONE;
        }

        double overlapX = Math.min(playerRect.getMaxX(), otherRect.getMaxX()) - Math.max(playerRect.getMinX(), otherRect.getMinX());
        double overlapY = Math.min(playerRect.getMaxY(), otherRect.getMaxY()) - Math.max(playerRect.getMinY(), otherRect.getMinY());
        double overlapArea = overlapX * overlapY;
        double minArea = Math.min(playerRect.getWidth() * playerRect.getHeight(), otherRect.getWidth() * otherRect.getHeight());
        double overlapRatio = overlapArea / minArea;

        if (overlapRatio < 0.15) {
            return CollisionResult.NONE;
        }

        if (other instanceof Jellyfish) {
            return CollisionResult.HIT_JELLYFISH;
        }

        if (other instanceof Shark) {
            return CollisionResult.HIT_SHARK;
        }

        int playerLevel = player.getSizeLevel();
        int otherLevel = other.getSizeLevel();

        if (otherLevel < playerLevel) {
            return CollisionResult.EAT;
        } else if (otherLevel > playerLevel) {
            return CollisionResult.BE_EATEN;
        } else {
            return CollisionResult.NONE;
        }
    }

    public static boolean isWithinBounds(BaseFish fish, int screenWidth, int screenHeight) {
        return fish.getX() >= -fish.getWidth() &&
               fish.getX() <= screenWidth &&
               fish.getY() >= 0 &&
               fish.getY() <= screenHeight;
    }

    public static void constrainToBounds(BaseFish fish, int screenWidth, int screenHeight) {
        if (fish.getX() < 0) {
            fish.setX(0);
        }
        if (fish.getX() + fish.getWidth() > screenWidth) {
            fish.setX(screenWidth - fish.getWidth());
        }
        if (fish.getY() < 0) {
            fish.setY(0);
        }
        if (fish.getY() + fish.getHeight() > screenHeight) {
            fish.setY(screenHeight - fish.getHeight());
        }
    }
}