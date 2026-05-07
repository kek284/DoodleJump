package com.kozub.model;
import com.kozub.controller.InputHandler;
import com.kozub.view.Camera;

public class World {
    Player player;
    PlatformManager platformManager;
    Camera camera;
    double gameWidth;
    double gameHeight;
    int score;
    String playerName = "";
    boolean isGameOver;
    boolean start;
    private boolean landedThisFrame;
    private boolean brokePlatformThisFrame;
    private boolean springThisFrame;
    private final double startPlayerY;
    private double bestPlayerY;
    private static final int SPRING_MIN_SCORE = 500;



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
        this.landedThisFrame = false;
        this.brokePlatformThisFrame = false;
        this.springThisFrame = false;
        this.start = false;
    }

    public void startGame() {
        this.start = true;
    }

    public void update() {
        if (!start) {
            return;
        }
        if (isGameOver) {
            return;
        }

        landedThisFrame = false;
        brokePlatformThisFrame = false;
        springThisFrame = false;

        syncGroundedState();
        player.update();
        player.clampPosition(0, gameWidth);

        checkCollisions();
        camera.update(player.getY());
        updateScore();
        platformManager.update(player.getY(), camera.getY(), score);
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
                boolean brokePlatform = platform.onLanded();
                boolean platwithspring = platform.getSpring();
                if (platwithspring) {
                    player.superjump();
                    springThisFrame = true;
                }
                if (!platform.isSolid()) {
                    platformManager.getPlatforms().remove(platform);
                }

                landedThisFrame = true;
                brokePlatformThisFrame = brokePlatformThisFrame || brokePlatform;

            }
        }
    }

    public boolean consumeLandedThisFrame() {
        boolean value = landedThisFrame;
        landedThisFrame = false;
        return value;
    }

    public boolean consumeBrokePlatformThisFrame() {
        boolean value = brokePlatformThisFrame;
        brokePlatformThisFrame = false;
        return value;
    }

    public boolean consumeSpringThisFrame() {
        boolean value = springThisFrame;
        springThisFrame = false;
        return value;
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
    private boolean checkEnter (InputHandler in) {
        return in.isEnter();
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
    public boolean isStart() {return start;}

    public boolean isGameOver() {
        return isGameOver;
    }
    public String getPlayerName() {
        return playerName == null ? "" : playerName;
    }

    public void setPlayerName(String name) {
        if (name == null) {
            this.playerName = "";
            return;
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            this.playerName = "";
            return;
        }
        this.playerName = trimmed;
    }
    public boolean canStartMakeSpring(int score) {
        return score >= SPRING_MIN_SCORE;
    }
}
