package com.kozub;

import com.almasb.fxgl.input.UserAction;
import com.kozub.controller.InputHandler;
import com.kozub.model.World;
import com.kozub.view.Renderer;
import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import javafx.scene.input.KeyCode;

import static com.almasb.fxgl.dsl.FXGL.getGameScene;
import static com.almasb.fxgl.dsl.FXGL.getInput;

public class GameApp extends GameApplication {

    private World world;
    private Renderer renderer;
    private InputHandler inputHandler;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(400);
        settings.setHeight(600);
        settings.setTitle("Doodle Jump");
    }

    @Override
    protected void initGame() {
        // Создаём мир
        world = new World(400, 600, 25, 200, 500, 60, 15, 60, 120);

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

        // Клавиша R для рестарта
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
        world = new World(400, 600, 25, 200, 200, 60, 15, 60, 120);
//                                  ↑ старт Y = 200
                                 inputHandler = new InputHandler();
    }

    public static void main(String[] args) {
        launch(args);
    }
}