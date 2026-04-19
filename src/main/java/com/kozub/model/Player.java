package com.kozub.model;

public class Player {
    private double x;
    private double y;
    private double width, height;
    private double velocityX;
    private double velocityY;
    private boolean isOnPlatform;
    private double GRAVITY = 0.2;  // было 0.1 (слишком медленно)
    private double JUMP_POWER = -8.0;  // было -6.0

    private double MOVE_SPEED = 3.0;

    public Player(double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.velocityX = 0;
        this.velocityY = 0;
        this.isOnPlatform = false;
    }

    public void update() {
        velocityY += GRAVITY;
        x += velocityX;
        y += velocityY;
        // Не даём игроку улететь выше 0



    }

    public void jump() {
        if (isOnPlatform) {
            velocityY = JUMP_POWER;
            isOnPlatform = false;
        }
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
        this.velocityY = 0;
        isOnPlatform = true;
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
