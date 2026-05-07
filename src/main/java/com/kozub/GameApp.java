package com.kozub;

import com.almasb.fxgl.input.UserAction;
import com.kozub.controller.InputHandler;
import com.kozub.model.ScoreEntry;
import com.kozub.model.World;
import com.kozub.view.Renderer;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.media.AudioClip;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.almasb.fxgl.dsl.FXGL.getGameScene;
import static com.almasb.fxgl.dsl.FXGL.getInput;
import static com.almasb.fxgl.dsl.FXGL.getDialogService;
public class GameApp extends GameApplication {

    private static final double PLAYER_SPRITE_SCALE = 1.0 / 50.0;
    private static final double PLATFORM_TARGET_WIDTH = 65.0;
    private static final Path SCORES_FILE = Paths.get(
            System.getProperty("user.dir"),
            "scores.txt"
    );

    private World world;
    private Renderer renderer;
    private InputHandler inputHandler;
    private double playerWidth;
    private double playerHeight;
    private double platformWidth;
    private double platformHeight;

    private String playerName = "";
    private final List<ScoreEntry> topScores = new ArrayList<>();
    private final Map<String, Integer> bestScoresByPlayer = new HashMap<>();


    private AudioClip landSfx;
    private AudioClip breakSfx;
    private AudioClip deathSfx;
    private AudioClip jumpSfx;
    private AudioClip springSfx;
    private AudioClip bgm;

    private boolean deathSfxPlayed;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(400);
        settings.setHeight(600);
        settings.setTitle("Doodle Jump");
    }

    @Override
    protected void initGame() {

        initAudio();

        Image playerSprite = Renderer.loadPlayerSprite();
        Image platformSprite = Renderer.load_platform();

        if (playerSprite != null) {
            playerWidth = Math.max(1.0, playerSprite.getWidth() * PLAYER_SPRITE_SCALE);
            playerHeight = Math.max(1.0, playerSprite.getHeight() * PLAYER_SPRITE_SCALE);
        } else {
            playerWidth = 25;
            playerHeight = 25;
        }

        if (platformSprite != null) {
            platformWidth = PLATFORM_TARGET_WIDTH;
            double aspect = platformSprite.getHeight() / platformSprite.getWidth();
            platformHeight = Math.max(1.0, platformWidth * aspect);
        } else {
            platformWidth = 60;
            platformHeight = 15;
        }
        double startPlayerX = (400 - playerWidth) / 2.0;

        world = new World(400, 600, playerWidth, playerHeight, startPlayerX, 500, platformWidth, platformHeight, 60, 120);

        renderer = new Renderer(400, 600);
        renderer.setTopScores(topScores);
        renderer.setCurrentPlayerRanking(playerName, null, null);

        loadScores();
        refreshScoreboardFor(playerName);

        getGameScene().addUINode(renderer.getCanvas());

        // Создаём обработчик ввода
        inputHandler = new InputHandler();

        startBgmIfPresent();

        // обработка клавиш
        setupInput();

    }

    private void setupInput() {
        // Клавиша A
        getInput().addAction(new UserAction("Left") {
            @Override
            protected void onAction() {
                inputHandler.keyPressed(KeyCode.A);
            }

            @Override
            protected void onActionEnd() {
                inputHandler.keyReleased(KeyCode.A);
            }
        }, KeyCode.A);

        // Клавиша D
        getInput().addAction(new UserAction("Right") {
            @Override
            protected void onAction() {
                inputHandler.keyPressed(KeyCode.D);
            }

            @Override
            protected void onActionEnd() {
                inputHandler.keyReleased(KeyCode.D);
            }
        }, KeyCode.D);

        // Стрелка влево
        getInput().addAction(new UserAction("LeftArrow") {
            @Override
            protected void onAction() {
                inputHandler.keyPressed(KeyCode.LEFT);
            }

            @Override
            protected void onActionEnd() {
                inputHandler.keyReleased(KeyCode.LEFT);
            }
        }, KeyCode.LEFT);

        // Стрелка вправо
        getInput().addAction(new UserAction("RightArrow") {
            @Override
            protected void onAction() {
                inputHandler.keyPressed(KeyCode.RIGHT);
            }

            @Override
            protected void onActionEnd() {
                inputHandler.keyReleased(KeyCode.RIGHT);
            }
        }, KeyCode.RIGHT);

        // Пробел
        getInput().addAction(new UserAction("Jump") {
            @Override
            protected void onActionBegin() {
                inputHandler.keyPressed(KeyCode.SPACE);
            }
        }, KeyCode.SPACE);

        // Стрелка вверх (тоже прыжок)
        getInput().addAction(new UserAction("JumpUp") {
            @Override
            protected void onActionBegin() {
                inputHandler.keyPressed(KeyCode.UP);
            }
        }, KeyCode.UP);

        getInput().addAction(new UserAction("Restart") {
            @Override
            protected void onAction() {
                restartGame();
            }
        }, KeyCode.R);

        getInput().addAction(new UserAction("ChangePlayer") {
            @Override
            protected void onActionBegin() {
                changePlayer();
            }
        }, KeyCode.C);

        getInput().addAction(new UserAction("Start") {
            @Override
            protected void onActionBegin() {
                startGame();
            }
        }, KeyCode.ENTER);
    }

    private void startGame() {
        if (!world.isStart()) {

            if (playerName == null || playerName.trim().isEmpty()) {
                requestPlayerAndStart();
            } else {
                world.setPlayerName(playerName);
                refreshScoreboardFor(playerName);
                world.startGame();
            }
        }
    }

    @Override
    protected void onUpdate(double tpf) {
        boolean wasGameOver = world.isGameOver();

        if (!world.isStart()) {
            renderer.draw(world);
            return;
        }


        if (!wasGameOver) {
            inputHandler.handleInput(world.getPlayer());
            world.update();
        }

        if (!wasGameOver && world.isGameOver()) {
            playSfxOnce(deathSfx);
            deathSfxPlayed = true;
            recordScore();
        }

        if (world.consumeBrokePlatformThisFrame()) {
            playSfxOnce(breakSfx);
        }

        if (world.consumeSpringThisFrame()) {
            playSfxOnce(springSfx);
        }

        if (world.consumeLandedThisFrame()) {
            playSfxOnce(landSfx != null ? landSfx : jumpSfx);
        }
            renderer.draw(world);
        }

    private void recordScore() {
        String name = world.getPlayerName();
        if (name == null || name.trim().isEmpty()) {
            name = "Player";
        }

        int score = world.getScore();
        bestScoresByPlayer.merge(name, score, Math::max);
        saveScores();
        refreshScoreboardFor(name);
    }

    private void loadScores() {
        if (!Files.exists(SCORES_FILE)) {
            return;
        }

        try {
            for (String line : Files.readAllLines(SCORES_FILE, StandardCharsets.UTF_8)) {
                int eq = line.lastIndexOf('=');
                String name = line.substring(0, eq).trim();
                int score = Integer.parseInt(line.substring(eq + 1).trim());
                bestScoresByPlayer.merge(name, score, Math::max);
            }
        } catch (Exception ignored) {
        }
    }

    private void saveScores() {
        try {
            StringBuilder sb = new StringBuilder();
            for (var entry : bestScoresByPlayer.entrySet()) {
                sb.append(entry.getKey()).append('=').append(entry.getValue()).append('\n');
            }

            Files.writeString(SCORES_FILE, sb.toString(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    private void refreshScoreboardFor(String currentPlayerName) {
        var entries = bestScoresByPlayer.entrySet();

        Comparator<ScoreEntry> byScoreDescThenName =
                Comparator.comparingInt(ScoreEntry::getScore).reversed()
                        .thenComparing(ScoreEntry::getName, String.CASE_INSENSITIVE_ORDER);

        List<ScoreEntry> ranking = entries.stream().map(e -> new ScoreEntry(e.getKey(), e.getValue())).sorted(byScoreDescThenName).toList();
        topScores.clear();
        int limit = Math.min(5, ranking.size());
        for (int i = 0; i < limit; i++) {
            topScores.add(ranking.get(i));
        }
        renderer.setTopScores(topScores);

        if (currentPlayerName == null || currentPlayerName.trim().isEmpty()) {
            renderer.setCurrentPlayerRanking("", null, null);
            return;
        }

        Integer best = bestScoresByPlayer.get(currentPlayerName);
        if (best == null) {
            renderer.setCurrentPlayerRanking(currentPlayerName, null, null);
            return;
        }

        int rank = -1;
        for (int i = 0; i < ranking.size(); i++) {
            if (currentPlayerName.equals(ranking.get(i).getName())) {
                rank = i + 1;
                break;
            }
        }
        renderer.setCurrentPlayerRanking(currentPlayerName, rank > 0 ? rank : null, best);
    }




    private void restartGame() {
        double startPlayerX = (400 - playerWidth) / 2.0;
        world = new World(400, 600, playerWidth, playerHeight, startPlayerX, 200, platformWidth, platformHeight, 60, 120);
        world.setPlayerName(playerName);
        inputHandler = new InputHandler();

        world.startGame();

        deathSfxPlayed = false;

    }

    private void changePlayer() {
        if (world == null || !world.isGameOver()) {
            return;
        }

        playerName = "";
        renderer.setCurrentPlayerRanking("", null, null);

        double startPlayerX = (400 - playerWidth) / 2.0;
        world = new World(400, 600, playerWidth, playerHeight, startPlayerX, 500, platformWidth, platformHeight, 60, 120);
        inputHandler = new InputHandler();

        requestPlayerAndStart();
    }

    private void initAudio() {
        //landSfx = loadClip("/sound/land.wav");
        breakSfx = loadClip("/sound/oi.wav");
        deathSfx = loadClip("/sound/death.wav");
        jumpSfx = loadClip("/sound/jump.wav");
        springSfx = loadClip("/sound/ogo.wav");
        bgm = loadClip("/sound/4bgm.wav");

        // Прыжок/отскок: делаем потише
        setClipVolume(landSfx, 0.25);
        setClipVolume(bgm, 0.1);

        setClipVolume(jumpSfx, 1.25);

        deathSfxPlayed = false;
    }

    private void setClipVolume(AudioClip clip, double volume) {
        if (clip == null) {
            return;
        }
        clip.setVolume(Math.max(0.0, Math.min(1.0, volume)));
    }

    private void startBgmIfPresent() {
        if (bgm == null) {
            return;
        }

        bgm.setCycleCount(AudioClip.INDEFINITE);
        bgm.play();
    }

    private AudioClip loadClip(String resourcePath) {
        URL url = GameApp.class.getResource(resourcePath);
        if (url == null) {
            return null;
        }
        return new AudioClip(url.toExternalForm());
    }

    private void playSfxOnce(AudioClip clip) {
        if (clip == null) {
            return;
        }
        clip.play();
    }

    private void requestPlayerAndStart() {
        getDialogService().showInputBox("Enter your name", name -> {
            if (name == null) {
                return;
            }

            String trimmed = name.trim();
            if (trimmed.isEmpty()) {
                return;
            }
            playerName = trimmed;
            world.setPlayerName(playerName);
            refreshScoreboardFor(playerName);
            world.startGame();
        });
    }
    public static void main(String[] args) {
        launch(args);
    }
}