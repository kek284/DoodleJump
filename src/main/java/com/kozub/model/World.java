package com.kozub.model;
import com.kozub.view.Camera;

public class World {
    Player player;
    PlatformManager platformManager;
    Camera camera;
    double gameWidth;
    double gameHeight;
    int score;
    boolean isGameOver;
    private boolean isFirstJump = true;  // новый флаг
    private double safeGroundY;
    private double highestPlayerY = 0;  // самая высокая позиция
// Y безопасной земли



    public World(double gameWidth, double gameHeight,
                 double playerSize, double playerStartX, double playerStartY,
                 double platformWidth, double platformHeight,
                 double minDistanceY, double maxDistanceY) {
        this.gameHeight = gameHeight;
        this.gameWidth = gameWidth;
        this.player = new Player(playerStartX, 200, playerSize, playerSize);         this.platformManager = new PlatformManager(gameWidth, gameHeight,
                platformWidth, platformHeight, minDistanceY,
                maxDistanceY);
        this.camera = new Camera(gameHeight);
        this.platformManager.generateInitialPlatforms(player.getY());
        this.score = 0;
        this.isGameOver = false;
        this.safeGroundY = gameHeight - 30;  // Y земли из PlatformManager
        this.isFirstJump = true;
    }

    public void update() {
        // 1. Обновляем игрока
        player.update();
        player.clampPosition(0, gameWidth);

        // 2. Обновляем камеру (после обновления игрока)
        camera.update(player.getY());

        // 3. Проверяем столкновения
        if (player.getVelocityY() > 0) {
            Platform platform = platformManager.getPlatformBelow(
                    player.getX(), player.getY(), player.getHeight());
            if (platform != null) {
                player.landOnPlatform(platform.getY());
                score += 100;
                System.out.println("Landed! Score: " + score);
            }
        }

        // 4. Обновляем менеджер платформ
        platformManager.update(player.getY(), camera.getY());

        // 5. Проверяем game over
        if (player.getY() > camera.getY() + gameHeight + 200) {
            isGameOver = true;
        }

        System.out.println("Player Y: " + player.getY() + ", Camera Y: " + camera.getY());
    }

    private void checkCollisions() {
        if (player.getVelocityY() > 0) {
            // Передаём X игрока тоже!
            Platform platform = platformManager.getPlatformBelow(
                    player.getX(),      // ← добавили X
                    player.getY(),
                    player.getHeight()
            );
            if (platform != null) {
                System.out.println("Landing on platform at Y: " + platform.getY() +
                        ", X: " + platform.getX());
                player.landOnPlatform(platform.getY());
                score += 100;
            }
        }
    }



    private void checkGameOver() {
        // Если это первый прыжок - не умираем, даже если упал
        if (isFirstJump) {
            // Проверяем, запрыгнул ли игрок на первую платформу
            if (player.isOnPlatform() && player.getY() < safeGroundY - 50) {
                isFirstJump = false;  // теперь можно умирать
            }
            return;  // выходим, не проверяя game over
        }

        // Обычная проверка game over
        if (player.getY() > camera.getY() + gameHeight + 200) {
            isGameOver = true;
        }
    }
    // Геттеры для Renderer
    public Player getPlayer() {
        return player;
    }

    public PlatformManager getPlatformManager() {
        return platformManager;
    }

    public Camera getCamera() {
        return camera;
    }

    public int getScore() {
        return score;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

}
