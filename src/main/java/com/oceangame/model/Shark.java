package com.oceangame.model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.util.Random;

public class Shark extends BaseFish {
    private static final Random random = new Random();
    private static final double MIN_SIZE = 80.0;
    private static final double MAX_SIZE = 150.0;
    private static final double MIN_SPEED = 1.5;
    private static final double MAX_SPEED = 3.5;

    private int screenWidth;
    private int screenHeight;
    private PlayerFish player;
    private boolean isAggressive;
    private int aiState;
    private int aiTimer;
    private double targetY;
    private int yMoveTimer;
    private boolean hasSpottedPlayer;
    private int aggressionTimer;

    public Shark(double x, double y, int screenWidth, int screenHeight) {
        this(x, y, screenWidth, screenHeight, null);
    }

    public Shark(double x, double y, int screenWidth, int screenHeight, PlayerFish player) {
        super(x, y,
              getRandomSize(),
              getRandomLevel(),
              getRandomSpeed(),
              new Color(150, 150, 150));

        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.player = player;
        this.isAggressive = false;
        this.aiState = 0;
        this.aiTimer = 0;
        this.targetY = y;
        this.yMoveTimer = random.nextInt(120) + 60;
        this.hasSpottedPlayer = false;
        this.aggressionTimer = 0;
    }

    private static double getRandomSize() {
        return MIN_SIZE + random.nextDouble() * (MAX_SIZE - MIN_SIZE);
    }

    private static int getRandomLevel() {
        return 8 + random.nextInt(3);
    }

    private static double getRandomSpeed() {
        return MIN_SPEED + random.nextDouble() * (MAX_SPEED - MIN_SPEED);
    }

    public void setPlayer(PlayerFish player) {
        this.player = player;
    }

    @Override
    public void move() {
        boolean playerInRange = false;
        double distanceToPlayer = Double.MAX_VALUE;

        if (player != null) {
            double dx = player.getX() - x;
            double dy = player.getY() - y;
            distanceToPlayer = Math.sqrt(dx * dx + dy * dy);

            if (distanceToPlayer < screenWidth * 0.4) {
                playerInRange = true;
            }
        }

        if (playerInRange && player != null) {
            if (!hasSpottedPlayer) {
                hasSpottedPlayer = true;
                isAggressive = random.nextDouble() < 0.7;
                aggressionTimer = random.nextInt(180) + 120;
            }

            if (isAggressive && aggressionTimer > 0) {
                aggressionTimer--;
                double dx = player.getX() - x;
                double dy = player.getY() - y;
                double distance = Math.sqrt(dx * dx + dy * dy);

                if (distance > 0) {
                    double ratio = speed * 1.3 / distance;
                    double moveX = dx * ratio;
                    double moveY = dy * ratio * 0.7;

                    x += moveX;
                    y += moveY;

                    if (moveX > 0) {
                        facingRight = true;
                    } else if (moveX < 0) {
                        facingRight = false;
                    }
                }
            } else {
                moveNormal();
                if (aggressionTimer <= 0) {
                    isAggressive = false;
                    hasSpottedPlayer = false;
                }
            }
        } else {
            hasSpottedPlayer = false;
            isAggressive = false;
            moveNormal();
        }

        if (y < 50) y = 50;
        if (y > screenHeight - height - 50) y = screenHeight - height - 50;
    }

    private void moveNormal() {
        if (facingRight) {
            x += speed;
        } else {
            x -= speed;
        }

        yMoveTimer--;
        if (yMoveTimer <= 0) {
            targetY = Math.max(50, Math.min(screenHeight - height - 50,
                    y + (random.nextDouble() - 0.5) * screenHeight * 0.5));
            yMoveTimer = random.nextInt(180) + 120;
        }

        double dy = targetY - y;
        if (Math.abs(dy) > 0.5) {
            y += dy * 0.015;
        }

        aiTimer++;
        if (aiTimer > 300) {
            aiState = random.nextInt(3);
            aiTimer = 0;
        }
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        double bodyX = x;
        double bodyY = y;
        double bodyWidth = width;
        double bodyHeight = height;

        Color bodyColor;
        if (isAggressive && aggressionTimer > 0) {
            bodyColor = new Color(180, 80, 80);
        } else {
            bodyColor = color;
        }

        g2d.setColor(bodyColor);

        Ellipse2D.Double body = new Ellipse2D.Double(bodyX, bodyY, bodyWidth, bodyHeight);
        g2d.fill(body);

        g2d.setColor(bodyColor.darker());
        double finX = bodyX + bodyWidth * 0.35;
        double finY = bodyY - bodyHeight * 0.4;
        int[] finXPoints = {(int) finX, (int) (finX + bodyWidth * 0.08), (int) (finX - bodyWidth * 0.08)};
        int[] finYPoints = {(int) finY, (int) (finY + bodyHeight * 0.5), (int) (finY + bodyHeight * 0.5)};
        g2d.fillPolygon(finXPoints, finYPoints, 3);

        g2d.setColor(new Color(100, 100, 100));
        if (facingRight) {
            int[] tailX = {(int) bodyX, (int) (bodyX - bodyWidth * 0.4), (int) (bodyX - bodyWidth * 0.4), (int) bodyX};
            int[] tailY = {(int) (bodyY + bodyHeight * 0.1), (int) (bodyY - bodyHeight * 0.1), (int) (bodyY + bodyHeight * 1.1), (int) (bodyY + bodyHeight * 0.9)};
            g2d.fillPolygon(tailX, tailY, 4);
        } else {
            int[] tailX = {(int) (bodyX + bodyWidth), (int) (bodyX + bodyWidth + bodyWidth * 0.4), (int) (bodyX + bodyWidth + bodyWidth * 0.4), (int) (bodyX + bodyWidth)};
            int[] tailY = {(int) (bodyY + bodyHeight * 0.1), (int) (bodyY - bodyHeight * 0.1), (int) (bodyY + bodyHeight * 1.1), (int) (bodyY + bodyHeight * 0.9)};
            g2d.fillPolygon(tailX, tailY, 4);
        }

        g2d.setColor(Color.WHITE);
        double eyeX = facingRight ? bodyX + bodyWidth * 0.75 : bodyX + bodyWidth * 0.1;
        double eyeY = bodyY + bodyHeight * 0.35;
        double eyeSize = bodyWidth * 0.08;
        Ellipse2D.Double eye = new Ellipse2D.Double(eyeX, eyeY, eyeSize, eyeSize);
        g2d.fill(eye);

        g2d.setColor(Color.BLACK);
        double pupilSize = eyeSize * 0.7;
        Ellipse2D.Double pupil = new Ellipse2D.Double(eyeX + (eyeSize - pupilSize) / 2, eyeY + (eyeSize - pupilSize) / 2, pupilSize, pupilSize);
        g2d.fill(pupil);

        g2d.setColor(new Color(200, 200, 200));
        for (int i = 0; i < 5; i++) {
            double gillX = bodyX + bodyWidth * 0.2 + i * bodyWidth * 0.05;
            double gillY = bodyY + bodyHeight * 0.5;
            g2d.drawLine((int) gillX, (int) (gillY - bodyHeight * 0.15),
                        (int) gillX, (int) (gillY + bodyHeight * 0.15));
        }

        g2d.setColor(bodyColor.darker());
        double sideFinX = bodyX + bodyWidth * 0.4;
        double sideFinY = bodyY + bodyHeight * 0.8;
        int[] sideFinXPoints = {(int) sideFinX, (int) (sideFinX + bodyWidth * 0.12), (int) (sideFinX - bodyWidth * 0.05)};
        int[] sideFinYPoints = {(int) sideFinY, (int) (sideFinY + bodyHeight * 0.3), (int) (sideFinY + bodyHeight * 0.3)};
        g2d.fillPolygon(sideFinXPoints, sideFinYPoints, 3);
    }

    public boolean isOffScreen() {
        if (facingRight) {
            return x > screenWidth + width * 2;
        } else {
            return x < -width * 2;
        }
    }

    public boolean isAggressive() {
        return isAggressive;
    }

    public int getEffectiveLevel() {
        return 10;
    }
}