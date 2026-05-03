package com.oceangame.model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.util.Random;

public class EnemyFish extends BaseFish {
    private static final Random random = new Random();
    private static final double MIN_BASE_SIZE = 20.0;
    private static final double MAX_BASE_SIZE = 100.0;
    private static final double MIN_SPEED = 1.0;
    private static final double MAX_SPEED = 4.0;

    private int screenWidth;
    private int screenHeight;
    private double targetY;
    private int yMoveTimer;
    private int aiBehavior;
    private int aiTimer;

    public enum FishType {
        SMALL(1, 2, new Color(255, 200, 100)),
        MEDIUM(3, 5, new Color(200, 150, 100)),
        LARGE(6, 8, new Color(150, 100, 50)),
        HUGE(9, 10, new Color(100, 50, 0));

        public final int minLevel;
        public final int maxLevel;
        public final Color baseColor;

        FishType(int minLevel, int maxLevel, Color baseColor) {
            this.minLevel = minLevel;
            this.maxLevel = maxLevel;
            this.baseColor = baseColor;
        }
    }

    public EnemyFish(double x, double y, FishType type, int screenWidth, int screenHeight) {
        this(x, y, type, screenWidth, screenHeight, false);
    }

    public EnemyFish(double x, double y, FishType type, int screenWidth, int screenHeight, boolean spawnRight) {
        super(x, y,
              getBaseSize(type),
              getRandomLevel(type),
              getRandomSpeed(type),
              getRandomColor(type.baseColor));

        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.facingRight = !spawnRight;
        this.targetY = y;
        this.yMoveTimer = random.nextInt(60) + 30;
        this.aiBehavior = random.nextInt(3);
        this.aiTimer = 0;
    }

    private static double getBaseSize(FishType type) {
        double baseSize;
        switch (type) {
            case SMALL:
                baseSize = MIN_BASE_SIZE + random.nextDouble() * 15;
                break;
            case MEDIUM:
                baseSize = 35 + random.nextDouble() * 20;
                break;
            case LARGE:
                baseSize = 55 + random.nextDouble() * 20;
                break;
            case HUGE:
                baseSize = 75 + random.nextDouble() * (MAX_BASE_SIZE - 75);
                break;
            default:
                baseSize = MIN_BASE_SIZE;
        }
        return baseSize;
    }

    private static int getRandomLevel(FishType type) {
        return type.minLevel + random.nextInt(type.maxLevel - type.minLevel + 1);
    }

    private static double getRandomSpeed(FishType type) {
        double baseSpeed;
        switch (type) {
            case SMALL:
                baseSpeed = MIN_SPEED + random.nextDouble() * 1.5;
                break;
            case MEDIUM:
                baseSpeed = 2.0 + random.nextDouble() * 1.5;
                break;
            case LARGE:
                baseSpeed = 1.5 + random.nextDouble() * 1.5;
                break;
            case HUGE:
                baseSpeed = 1.0 + random.nextDouble() * 1.0;
                break;
            default:
                baseSpeed = MIN_SPEED;
        }
        return baseSpeed;
    }

    private static Color getRandomColor(Color baseColor) {
        int r = baseColor.getRed() + random.nextInt(30) - 15;
        int g = baseColor.getGreen() + random.nextInt(30) - 15;
        int b = baseColor.getBlue() + random.nextInt(30) - 15;

        r = Math.max(0, Math.min(255, r));
        g = Math.max(0, Math.min(255, g));
        b = Math.max(0, Math.min(255, b));

        return new Color(r, g, b);
    }

    @Override
    public void move() {
        if (facingRight) {
            x += speed;
        } else {
            x -= speed;
        }

        yMoveTimer--;
        if (yMoveTimer <= 0) {
            targetY = Math.max(50, Math.min(screenHeight - height - 50,
                    y + (random.nextDouble() - 0.5) * screenHeight * 0.4));
            yMoveTimer = random.nextInt(90) + 60;
        }

        double dy = targetY - y;
        if (Math.abs(dy) > 0.5) {
            y += dy * 0.02;
        }

        aiTimer++;
        if (aiTimer > 120) {
            aiBehavior = random.nextInt(3);
            aiTimer = 0;
        }

        if (aiBehavior == 1 && random.nextInt(60) == 0) {
            targetY = Math.max(50, Math.min(screenHeight - height - 50,
                    y + (random.nextDouble() - 0.5) * screenHeight * 0.3));
        }
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        g2d.setColor(color);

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
        double eyeSize = bodyWidth * 0.1;
        Ellipse2D.Double eye = new Ellipse2D.Double(eyeX, eyeY, eyeSize, eyeSize);
        g2d.fill(eye);

        g2d.setColor(Color.BLACK);
        double pupilSize = eyeSize * 0.6;
        Ellipse2D.Double pupil = new Ellipse2D.Double(eyeX + (eyeSize - pupilSize) / 2, eyeY + (eyeSize - pupilSize) / 2, pupilSize, pupilSize);
        g2d.fill(pupil);

        g2d.setColor(color.darker());
        if (sizeLevel >= 5) {
            double finX = bodyX + bodyWidth * 0.4;
            double finY = bodyY - bodyHeight * 0.2;
            int[] finXPoints = {(int) finX, (int) (finX + bodyWidth * 0.1), (int) (finX - bodyWidth * 0.1)};
            int[] finYPoints = {(int) finY, (int) (finY + bodyHeight * 0.35), (int) (finY + bodyHeight * 0.35)};
            g2d.fillPolygon(finXPoints, finYPoints, 3);
        }
    }

    public boolean isOffScreen() {
        if (facingRight) {
            return x > screenWidth + width;
        } else {
            return x < -width;
        }
    }
}