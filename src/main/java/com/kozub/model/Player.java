package com.kozub.model;

public class Player {
    private double x;
    private double y;
    private double previousY;
    private double width, height;
    private double velocityX;
    private double velocityY;
    private boolean isOnPlatform;
    private static final double GRAVITY = 0.3;
    private static final double JUMP_POWER = -12.0;
    private static final double JUMP_SUPER = -20.0;

    private static final double MOVE_SPEED = 5.0;

    public Player(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.previousY = y;
        this.velocityX = 0;
        this.velocityY = 0;
        this.isOnPlatform = false;
    }

    public void update() {
        previousY = y;

        if (!isOnPlatform) {
            velocityY += GRAVITY;
        } else {
            velocityY = 0;
        }

        x += velocityX;
        y += velocityY;
    }

    public void jump() {
        if (isOnPlatform) {
            velocityY = JUMP_POWER;
            isOnPlatform = false;
        }
    }
    public void superjump() {
        velocityY = JUMP_SUPER;
        isOnPlatform = false;
    }

    public void moveLeft() {
        velocityX = -MOVE_SPEED;
    }
    public void moveRight() {
        velocityX = MOVE_SPEED;
    }

    public void clampPosition(double minX, double maxX) {
        if (x < minX) {
            x = minX;
        }
        if (x > maxX - width) {
            x = maxX - width;
        }
    }

    public void landOnPlatform(double platformY) {
        this.y = platformY - this.height;
        this.velocityY = JUMP_POWER;
        isOnPlatform = false;
    }
    public void stopMoving() {
        velocityX = 0;
    }


    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }
    public double getPreviousY() {
        return previousY;
    }
    public double getWidth() {
        return width;
    }
    public double getHeight() {
        return height;
    }
    public double getVelocityX() {
        return velocityX;
    }
    public double getVelocityY() {
        return velocityY;
    }
    public boolean isOnPlatform() {
        return isOnPlatform;
    }
    public void setOnPlatform(boolean value) {
        this.isOnPlatform = value;
    }

}
