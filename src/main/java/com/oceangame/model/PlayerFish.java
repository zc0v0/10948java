package com.oceangame.model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

public class PlayerFish extends BaseFish {
    private static final double BASE_SIZE = 30.0;
    private static final double BASE_SPEED = 3.0;
    private static final int MAX_SIZE_LEVEL = 10;
    private static final int FISH_TO_EAT_PER_LEVEL = 3;

    private int fishEaten;
    private int totalFishEaten;
    private boolean invincible;
    private int invincibleTimer;
    private double targetX;
    private double targetY;
    private boolean hasTarget;

    public PlayerFish(double x, double y) {
        super(x, y, BASE_SIZE, 1, BASE_SPEED, new Color(100, 180, 255));
        this.fishEaten = 0;
        this.totalFishEaten = 0;
        this.invincible = false;
        this.invincibleTimer = 0;
        this.hasTarget = false;
    }

    @Override
    public void move() {
        if (invincible) {
            invincibleTimer--;
            if (invincibleTimer <= 0) {
                invincible = false;
            }
        }

        if (hasTarget) {
            double dx = targetX - x;
            double dy = targetY - y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance > speed) {
                double ratio = speed / distance;
                x += dx * ratio;
                y += dy * ratio;

                if (dx > 0) {
                    facingRight = true;
                } else if (dx < 0) {
                    facingRight = false;
                }
            } else {
                x = targetX;
                y = targetY;
                hasTarget = false;
            }
        }
    }

    public void moveTowards(int mouseX, int mouseY) {
        targetX = mouseX - width / 2;
        targetY = mouseY - height / 2;
        hasTarget = true;
    }

    public void moveUp() {
        y -= speed;
    }

    public void moveDown() {
        y += speed;
    }

    public void moveLeft() {
        x -= speed;
        facingRight = false;
        hasTarget = false;
    }

    public void moveRight() {
        x += speed;
        facingRight = true;
        hasTarget = false;
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        if (invincible && invincibleTimer % 10 < 5) {
            g2d.setColor(Color.WHITE);
        } else {
            g2d.setColor(color);
        }

        double bodyX = x;
        double bodyY = y;
        double bodyWidth = width;
        double bodyHeight = height;

        Ellipse2D.Double body = new Ellipse2D.Double(bodyX, bodyY, bodyWidth, bodyHeight);
        g2d.fill(body);

        g2d.setColor(color.darker());
        if (facingRight) {
            int[] tailX = {(int) bodyX, (int) (bodyX - bodyWidth * 0.3), (int) bodyX};
            int[] tailY = {(int) (bodyY + bodyHeight * 0.2), (int) (bodyY + bodyHeight * 0.5), (int) (bodyY + bodyHeight * 0.8)};
            g2d.fillPolygon(tailX, tailY, 3);
        } else {
            int[] tailX = {(int) (bodyX + bodyWidth), (int) (bodyX + bodyWidth + bodyWidth * 0.3), (int) (bodyX + bodyWidth)};
            int[] tailY = {(int) (bodyY + bodyHeight * 0.2), (int) (bodyY + bodyHeight * 0.5), (int) (bodyY + bodyHeight * 0.8)};
            g2d.fillPolygon(tailX, tailY, 3);
        }

        g2d.setColor(Color.WHITE);
        double eyeX = facingRight ? bodyX + bodyWidth * 0.7 : bodyX + bodyWidth * 0.15;
        double eyeY = bodyY + bodyHeight * 0.3;
        double eyeSize = bodyWidth * 0.12;
        Ellipse2D.Double eye = new Ellipse2D.Double(eyeX, eyeY, eyeSize, eyeSize);
        g2d.fill(eye);

        g2d.setColor(Color.BLACK);
        double pupilSize = eyeSize * 0.6;
        Ellipse2D.Double pupil = new Ellipse2D.Double(eyeX + (eyeSize - pupilSize) / 2, eyeY + (eyeSize - pupilSize) / 2, pupilSize, pupilSize);
        g2d.fill(pupil);

        g2d.setColor(color.darker());
        double finX = bodyX + bodyWidth * 0.3;
        double finY = bodyY - bodyHeight * 0.15;
        int[] finXPoints = {(int) finX, (int) (finX + bodyWidth * 0.15), (int) (finX - bodyWidth * 0.15)};
        int[] finYPoints = {(int) finY, (int) (finY + bodyHeight * 0.3), (int) (finY + bodyHeight * 0.3)};
        g2d.fillPolygon(finXPoints, finYPoints, 3);
    }

    public void eatFish(int fishSizeLevel) {
        if (fishSizeLevel < sizeLevel) {
            fishEaten++;
            totalFishEaten++;

            if (fishEaten >= FISH_TO_EAT_PER_LEVEL && sizeLevel < MAX_SIZE_LEVEL) {
                grow();
                fishEaten = 0;
            }
        }
    }

    private void grow() {
        sizeLevel++;
        updateSize();
        speed = BASE_SPEED - (sizeLevel - 1) * 0.15;
        if (speed < 1.5) {
            speed = 1.5;
        }

        switch (sizeLevel) {
            case 2:
                color = new Color(80, 150, 255);
                break;
            case 3:
                color = new Color(60, 130, 255);
                break;
            case 4:
                color = new Color(40, 110, 255);
                break;
            case 5:
                color = new Color(20, 90, 220);
                break;
            case 6:
                color = new Color(0, 70, 180);
                break;
            case 7:
                color = new Color(0, 50, 150);
                break;
            case 8:
                color = new Color(0, 30, 120);
                break;
            case 9:
                color = new Color(0, 20, 100);
                break;
            case 10:
                color = new Color(0, 10, 80);
                break;
        }
    }

    public void makeInvincible(int duration) {
        invincible = true;
        invincibleTimer = duration;
    }

    public boolean isInvincible() {
        return invincible;
    }

    public int getFishEaten() {
        return fishEaten;
    }

    public int getTotalFishEaten() {
        return totalFishEaten;
    }

    public int getFishToEatPerLevel() {
        return FISH_TO_EAT_PER_LEVEL;
    }

    public int getMaxSizeLevel() {
        return MAX_SIZE_LEVEL;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public boolean canEat(BaseFish otherFish) {
        return otherFish.getSizeLevel() < this.sizeLevel;
    }
}