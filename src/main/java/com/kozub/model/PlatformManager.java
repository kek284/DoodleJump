package com.kozub.model;


import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.almasb.fxgl.core.math.FXGLMath.random;


public class PlatformManager {
    List<Platform> platformList;
    Random random;
    double gameWidth;
    double gameHeight;
    double platformWidth;
    double platformHeight;
    double minDistance_Y;
    double maxDistance_Y;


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

        // 1. Земля внизу (всегда есть куда упасть)
//        Platform ground = new Platform(0, gameHeight - 30, gameWidth, 20);
//        platformList.add(ground);

        // 2. Платформа ПРЯМО ПОД игроком (больший Y)
        double currentY = playerY + 80;  // на 80 пикселей ниже ног игрока
        Platform startPlatform = new Platform(gameWidth / 2 - platformWidth / 2,
                currentY, platformWidth, platformHeight);
        platformList.add(startPlatform);

        // 3. Генерируем платформы ЕЩЁ НИЖЕ (увеличивая Y)
        for (int i = 0; i < 10; i++) {
            currentY += random.nextDouble(minDistance_Y, maxDistance_Y);
            double plat_x = random.nextDouble(50, gameWidth - platformWidth - 50);
            Platform p = new Platform(plat_x, currentY, platformWidth, platformHeight);
            platformList.add(p);
        }

        System.out.println("Generated " + platformList.size() + " platforms");
        System.out.println("Player Y: " + playerY);
        System.out.println("First platform below at Y: " + (playerY + 80));
        System.out.println("Last platform at Y: " + currentY);
    }
    public void generatePlatformAbove(double currentHighestY) {
        double newY = currentHighestY - random.nextDouble(minDistance_Y, maxDistance_Y);
        double plat_x = random.nextDouble(50, gameWidth - platformWidth - 50);
        Platform p = new Platform(plat_x, newY, platformWidth, platformHeight);
        platformList.add(p);
    }

    public void removePlatformsBelow(double cameraY) {
        platformList.removeIf(platform -> platform.getY() > cameraY + gameHeight + 100);
    }
    public Platform getPlatformBelow(double playerX, double playerY, double playerHeight) {
        Platform closestPlatform = null;
        double minY = Double.MAX_VALUE;
        double maxDistance = 100.0;
        double playerFeetY = playerY + playerHeight;

        for (Platform platform : platformList) {
            double platformY = platform.getY();
            double platformX = platform.getX();
            double platformRight = platformX + platform.getWidth();
            double playerRight = playerX + playerHeight;  // используем height как ширину

            // Проверяем: платформа по Y в пределах досягаемости
            boolean yValid = Math.abs(platformY - playerFeetY) < maxDistance;

            // Проверяем: игрок НАД платформой по X (пересечение по горизонтали)
            boolean xValid = (playerX < platformRight && playerRight > platformX);

            if (yValid && xValid) {
                if (platformY < minY) {
                    minY = platformY;
                    closestPlatform = platform;
                }
            }
        }
        return closestPlatform;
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
        //удилть старые платформы снизу
        removePlatformsBelow(cameraY);

        //проверка надо ли создать новую платформу сверху
        double highestPlatformY = getHighestPlatformY();  // ищем минимальный Y среди платформ
        if (highestPlatformY > playerY - 300) {  // если самая верхняя платформа ниже игрока на 300 пикселей
            generatePlatformAbove(highestPlatformY);
        }



    }


}
