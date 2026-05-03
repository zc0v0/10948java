package com.oceangame.model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.util.Random;

public class Jellyfish extends BaseFish {
    private static final Random random = new Random();
    private static final double MIN_SIZE = 25.0;
    private static final double MAX_SIZE = 60.0;
    private static final double MIN_SPEED = 0.8;
    private static final double MAX_SPEED = 2.0;

    private int screenWidth;
    private int screenHeight;
    private double pulsationPhase;
    private double pulsationSpeed;
    private int tentacleCount;
    private boolean moveUp;
    private int moveTimer;

    public Jellyfish(double x, double y, int screenWidth, int screenHeight) {
        super(x, y,
              getRandomSize(),
              getRandomLevel(),
              getRandomSpeed(),
              getRandomColor());

        this.screenWidth = screenWidth;
        this.screenHeight = screenHeight;
        this.pulsationPhase = random.nextDouble() * Math.PI * 2;
        this.pulsationSpeed = 0.05 + random.nextDouble() * 0.05;
        this.tentacleCount = 4 + random.nextInt(4);
        this.facingRight = random.nextBoolean();
        this.moveUp = random.nextBoolean();
        this.moveTimer = random.nextInt(60) + 30;
    }

    private static double getRandomSize() {
        return MIN_SIZE + random.nextDouble() * (MAX_SIZE - MIN_SIZE);
    }

    private static int getRandomLevel() {
        return 4 + random.nextInt(4);
    }

    private static double getRandomSpeed() {
        return MIN_SPEED + random.nextDouble() * (MAX_SPEED - MIN_SPEED);
    }

    private static Color getRandomColor() {
        Color[] colors = {
            new Color(255, 150, 200),
            new Color(200, 150, 255),
            new Color(150, 200, 255),
            new Color(200, 255, 200),
            new Color(255, 200, 150)
        };
        return colors[random.nextInt(colors.length)];
    }

    @Override
    public void move() {
        pulsationPhase += pulsationSpeed;
        if (pulsationPhase > Math.PI * 2) {
            pulsationPhase -= Math.PI * 2;
        }

        if (facingRight) {
            x += speed * 0.5;
        } else {
            x -= speed * 0.5;
        }

        moveTimer--;
        if (moveTimer <= 0) {
            moveUp = !moveUp;
            moveTimer = random.nextInt(80) + 40;
        }

        double verticalSpeed = speed * (0.3 + Math.sin(pulsationPhase) * 0.2);
        if (moveUp) {
            y -= verticalSpeed;
        } else {
            y += verticalSpeed;
        }

        if (y < 30) {
            y = 30;
            moveUp = false;
        }
        if (y > screenHeight - height - 30) {
            y = screenHeight - height - 30;
            moveUp = true;
        }
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

        double pulsation = 0.8 + Math.sin(pulsationPhase) * 0.2;
        double bellWidth = width * pulsation;
        double bellHeight = height * 0.7 * pulsation;
        double bellX = x + (width - bellWidth) / 2;
        double bellY = y;

        Color transparentColor = new Color(
            color.getRed(),
            color.getGreen(),
            color.getBlue(),
            180
        );
        g2d.setColor(transparentColor);

        Ellipse2D.Double bell = new Ellipse2D.Double(bellX, bellY, bellWidth, bellHeight);
        g2d.fill(bell);

        g2d.setColor(color.darker());
        for (int i = 0; i <= 20; i++) {
            double angle = Math.PI * i / 20;
            double px = bellX + bellWidth / 2 + Math.cos(angle) * bellWidth / 2;
            double py = bellY + bellHeight / 2 + Math.sin(angle) * bellHeight / 2;
            if (i > 0 && i < 20) {
                g2d.drawLine((int) (bellX + bellWidth / 2), (int) (bellY + bellHeight),
                           (int) px, (int) py);
            }
        }

        g2d.setColor(color);
        double tentacleBaseY = bellY + bellHeight;
        double tentacleSpacing = bellWidth / (tentacleCount + 1);

        for (int i = 0; i < tentacleCount; i++) {
            double tentacleX = bellX + tentacleSpacing * (i + 1);
            double tentacleLength = height * 0.8 * (0.7 + random.nextDouble() * 0.6);
            double waveOffset = pulsationPhase * 2 + i * 0.5;

            int[] xPoints = new int[10];
            int[] yPoints = new int[10];

            for (int j = 0; j < 10; j++) {
                double progress = (double) j / 9;
                xPoints[j] = (int) (tentacleX + Math.sin(waveOffset + progress * 3) * 5);
                yPoints[j] = (int) (tentacleBaseY + progress * tentacleLength);
            }

            g2d.setColor(new Color(
                color.getRed(),
                color.getGreen(),
                color.getBlue(),
                150
            ));

            for (int j = 0; j < 9; j++) {
                g2d.drawLine(xPoints[j], yPoints[j], xPoints[j + 1], yPoints[j + 1]);
            }
        }

        g2d.setColor(new Color(255, 255, 255, 100));
        double eyeX = bellX + bellWidth * 0.3;
        double eyeY = bellY + bellHeight * 0.3;
        double eyeSize = bellWidth * 0.08;
        Ellipse2D.Double leftEye = new Ellipse2D.Double(eyeX, eyeY, eyeSize, eyeSize);
        g2d.fill(leftEye);

        eyeX = bellX + bellWidth * 0.6;
        Ellipse2D.Double rightEye = new Ellipse2D.Double(eyeX, eyeY, eyeSize, eyeSize);
        g2d.fill(rightEye);
    }

    public boolean isOffScreen() {
        if (facingRight) {
            return x > screenWidth + width;
        } else {
            return x < -width;
        }
    }

    public int getEffectiveLevel() {
        return 10;
    }
}