package com.kozub.model;


import com.kozub.view.Camera;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class PlatformManager {
    List<Platform> platformList;
    Random random;
    double gameWidth;
    double gameHeight;
    double platformWidth;
    double platformHeight;
    double minDistance_Y;
    double maxDistance_Y;
    double breakChance = 0.4;
    double springChance = 0.1;
    int springMinScore = 500;


    public PlatformManager(double gameWidth, double gameHeight,
                           double platformWidth, double platformHeight,
                           double minDistance_Y, double maxDistance_Y) {
        this.gameWidth = gameWidth;
        this.gameHeight = gameHeight;
        this.platformWidth = platformWidth;
        this.platformHeight = platformHeight;
        this.maxDistance_Y = maxDistance_Y;
        this.minDistance_Y = minDistance_Y;
        this.platformList = new ArrayList<>();
        this.random = new Random();

    }
    public void generateInitialPlatforms(double playerY){
        platformList.clear();

        // Платформа прямо под стартовой позицией игрока, чтобы он всегда мог приземлиться.
        double currentY = playerY + 80;
        Platform startPlatform = new Platform(gameWidth / 2 - platformWidth / 2,
                currentY, platformWidth, platformHeight);
        startPlatform.setBreakAfterFirstLand(false);
        platformList.add(startPlatform);

        for (int i = 0; i < 10; i++) {

            currentY -= random.nextDouble(minDistance_Y, maxDistance_Y);
            double plat_x = random.nextDouble(50, gameWidth - platformWidth - 50);
            Platform p = new Platform(plat_x, currentY, platformWidth, platformHeight);
            boolean isBreak = random.nextDouble() < breakChance;

            p.setBreakAfterFirstLand(isBreak);
            platformList.add(p);
        }
    }

    public void generatePlatformAbove(double currentHighestY) {

        double newY = currentHighestY - random.nextDouble(minDistance_Y, maxDistance_Y);
        double plat_x = random.nextDouble(50, gameWidth - platformWidth - 50);
        Platform p = new Platform(plat_x, newY, platformWidth, platformHeight);
        boolean isBreak = random.nextDouble() < breakChance;
        boolean isSpring = random.nextDouble() < springChance;
        p.setSpringType(isSpring && !isBreak);
        p.setBreakAfterFirstLand(isBreak);
        platformList.add(p);

    }


    public void removePlatformsBelow(double cameraY) {
        platformList.removeIf(platform -> platform.getY() > cameraY + gameHeight + 100);
    }

    public Platform findLandingPlatform(double playerX, double playerWidth,
                                        double previousFeetY, double currentFeetY) {
        Platform candidate = null;
        double minCrossedY = Double.MAX_VALUE;

        for (Platform platform : platformList) {
            if (!platform.canOnLand()) {
                continue;
            }
            double platformY = platform.getY();
            double platformX = platform.getX();
            double platformRight = platformX + platform.getWidth();
            double playerRight = playerX + playerWidth;

            boolean overlapsX = playerX < platformRight && playerRight > platformX;
            boolean crossedTop = previousFeetY <= platformY && currentFeetY >= platformY;

            if (overlapsX && crossedTop && platformY < minCrossedY) {
                minCrossedY = platformY;
                candidate = platform;
            }
        }

        return candidate;
    }

    public boolean isStandingOnPlatform(double playerX, double playerY,
                                        double playerWidth, double playerHeight) {
        double feetY = playerY + playerHeight;
        double epsilon = 0.5;

        for (Platform platform : platformList) {
            if (!platform.isSolid()) {
                continue;
            }
            double platformTop = platform.getY();
            double platformLeft = platform.getX();
            double platformRight = platformLeft + platform.getWidth();
            double playerRight = playerX + playerWidth;

            boolean overlapsX = playerX < platformRight && playerRight > platformLeft;
            boolean isOnTop = Math.abs(feetY - platformTop) <= epsilon;

            if (overlapsX && isOnTop) {
                return true;
            }
        }

        return false;
    }
    public List<Platform> getPlatforms() {
        return platformList;
    }
    public double getHighestPlatformY() {
        if (platformList.isEmpty()) return 0;

        double min = Double.MAX_VALUE;
        for (Platform platform : platformList) {
            double Y = platform.getY();
            if (Y < min) {
                min = Y;
            }
        }
        return min;
    }

    public void update(double playerY, double cameraY) {
        removePlatformsBelow(cameraY);

        double highestPlatformY = getHighestPlatformY();
        if (highestPlatformY > cameraY - 200) {
            generatePlatformAbove(highestPlatformY);
        }
    }

    public void update(double playerY, double cameraY, int score) {
        boolean allowSprings = score >= springMinScore;
        double oldSpringChance = springChance;
        springChance = allowSprings ? oldSpringChance : 0.0;
        update(playerY, cameraY);
        springChance = oldSpringChance;
    }


}
