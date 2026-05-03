package com.kozub;

import com.almasb.fxgl.input.UserAction;
import com.kozub.controller.InputHandler;
import com.kozub.model.World;
import com.kozub.view.Renderer;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;


import static com.almasb.fxgl.dsl.FXGL.getGameScene;
import static com.almasb.fxgl.dsl.FXGL.getInput;

public class GameApp extends GameApplication {

    private static final double PLAYER_SPRITE_SCALE = 1.0 / 50.0;


    private World world;
    private Renderer renderer;
    private InputHandler inputHandler;
    private double playerWidth;
    private double playerHeight;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(400);
        settings.setHeight(600);
        settings.setTitle("Doodle Jump");
    }

    @Override
    protected void initGame() {
        Image playerSprite = Renderer.loadPlayerSprite();
        Image BG = Renderer.load_bg();

        if (playerSprite != null) {
            playerWidth = Math.max(1.0, playerSprite.getWidth() * PLAYER_SPRITE_SCALE);
            playerHeight = Math.max(1.0, playerSprite.getHeight() * PLAYER_SPRITE_SCALE);
        } else {
            playerWidth = 25;
            playerHeight = 25;
        }
        double startPlayerX = (400 - playerWidth) / 2.0;

        // Создаём мир
        world = new World(400, 600, playerWidth, playerHeight, startPlayerX, 500, 60, 15, 60, 120);

        // Создаём рендерер
        renderer = new Renderer(400, 600);

        // Добавляем Canvas в сцену FXGL
        getGameScene().addUINode(renderer.getCanvas());

        // Создаём обработчик ввода
        inputHandler = new InputHandler();

        // Регистрируем обработку клавиш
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
    }

    @Override
    protected void onUpdate(double tpf) {
        if (!world.isGameOver()) {
            inputHandler.handleInput(world.getPlayer());
            world.update();
        }

        // ОТРИСОВКА ЗДЕСЬ - ВАЖНО!
        renderer.draw(world);
    }

    private void restartGame() {
        double startPlayerX = (400 - playerWidth) / 2.0;
        world = new World(400, 600, playerWidth, playerHeight, startPlayerX, 200, 60, 15, 60, 120);
        inputHandler = new InputHandler();
    }

    public static void main(String[] args) {
        launch(args);
    }
}