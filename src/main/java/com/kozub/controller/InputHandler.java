package com.kozub.controller;

import com.kozub.model.Player;
import javafx.scene.input.KeyCode;

public class InputHandler {
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean jumpPressed = false;
    private boolean startPressed = false;


    public void handleInput(Player player) {
        if (leftPressed) {
            player.moveLeft();
        } else if (rightPressed) {
            player.moveRight();
        }
        else {
            player.stopMoving();
        } if (jumpPressed) {
            player.jump();
            jumpPressed = false;
        }
    }

    public void keyPressed(KeyCode key) {
        if (key == KeyCode.A || key == KeyCode.LEFT) {
            leftPressed = true;
        }if (key == KeyCode.D|| key == KeyCode.RIGHT) {
            rightPressed = true;
        } if (key == KeyCode.SPACE || key == KeyCode.UP) {
            jumpPressed = true;
        } if (key == KeyCode.ENTER) {
            startPressed = true;
        }
    }
    public boolean isEnter() {
        return startPressed;
    }


    public void keyReleased(KeyCode key) {
        if (key == KeyCode.A || key == KeyCode.LEFT) {
            leftPressed = false;
        }
        if (key == KeyCode.D || key == KeyCode.RIGHT) {
            rightPressed = false;
        }
    }
}