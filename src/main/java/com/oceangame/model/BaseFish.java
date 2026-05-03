package com.oceangame.model;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;

public abstract class BaseFish {
    protected double x;
    protected double y;
    protected double width;
    protected double height;
    protected double speed;
    protected Color color;
    protected boolean facingRight;
    protected int sizeLevel;
    protected double baseSize;

    public BaseFish(double x, double y, double baseSize, int sizeLevel, double speed, Color color) {
        this.x = x;
        this.y = y;
        this.baseSize = baseSize;
        this.sizeLevel = sizeLevel;
        this.speed = speed;
        this.color = color;
        this.facingRight = true;
        updateSize();
    }

    protected void updateSize() {
        double scale = 1.0 + (sizeLevel - 1) * 0.3;
        this.width = baseSize * scale;
        this.height = (baseSize * 0.6) * scale;
    }

    public abstract void move();

    public abstract void draw(Graphics g);

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, (int) width, (int) height);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public void setFacingRight(boolean facingRight) {
        this.facingRight = facingRight;
    }

    public int getSizeLevel() {
        return sizeLevel;
    }

    public void setSizeLevel(int sizeLevel) {
        this.sizeLevel = sizeLevel;
        updateSize();
    }

    public double getBaseSize() {
        return baseSize;
    }
}