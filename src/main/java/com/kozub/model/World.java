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
    private final double startPlayerY;
    private double bestPlayerY;



    public World(double gameWidth, double gameHeight,
                 double playerWidth, double playerHeight, double playerStartX, double playerStartY,
                 double platformWidth, double platformHeight,
                 double minDistanceY, double maxDistanceY) {
        this.gameHeight = gameHeight;
        this.gameWidth = gameWidth;
        this.player = new Player(playerStartX, playerStartY, playerWidth, playerHeight);
        this.platformManager = new PlatformManager(gameWidth, gameHeight,
                platformWidth, platformHeight, minDistanceY,
                maxDistanceY);
        this.camera = new Camera(gameHeight);
        this.platformManager.generateInitialPlatforms(player.getY());
        this.startPlayerY = playerStartY;
        this.bestPlayerY = playerStartY;
        this.score = 0;
        this.isGameOver = false;
    }

    public void update() {
        if (isGameOver) {
            return;
        }

        syncGroundedState();
        player.update();
        player.clampPosition(0, gameWidth);

        checkCollisions();
        camera.update(player.getY());
        platformManager.update(player.getY(), camera.getY());
        updateScore();
        checkGameOver();
    }

    private void checkCollisions() {
        if (player.getVelocityY() > 0) {
            double previousFeetY = player.getPreviousY() + player.getHeight();
            double currentFeetY = player.getY() + player.getHeight();

            Platform platform = platformManager.findLandingPlatform(

                    player.getX(),
                    player.getWidth(),
                    previousFeetY,
                    currentFeetY
            );

            if (platform != null) {
                player.landOnPlatform(platform.getY());
                platform.onLanded();
                if (!platform.isSolid()) {
                    platformManager.getPlatforms().remove(platform);
                }

            }
        }
    }
 
    private void syncGroundedState() {
        if (!player.isOnPlatform()) {
            return;
        }

        boolean stillSupported = platformManager.isStandingOnPlatform(
                player.getX(),
                player.getY(),
                player.getWidth(),
                player.getHeight()
        );

        if (!stillSupported) {
            player.setOnPlatform(false);
        }
    }

    private void checkGameOver() {
        if (player.getY() > camera.getY() + gameHeight + 200) {
            isGameOver = true;
        }
    }

    private void updateScore() {
        if (player.getY() < bestPlayerY) {
            bestPlayerY = player.getY();
        }

        double climbedDistance = Math.max(0, startPlayerY - bestPlayerY);
        score = (int) Math.floor(climbedDistance);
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
