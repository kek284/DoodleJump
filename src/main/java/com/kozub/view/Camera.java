package com.kozub.view;

public class Camera {
    private double y;
    private double screenHeight;
    private double maxHeight;

    public Camera(double screenHeight) {
        this.screenHeight = screenHeight;
        this.y = 0;
        this.maxHeight = Double.MAX_VALUE;  // ← начинаем с максимального значения!
    }

    public void update(double playerY) {
        // Обновляем maxHeight, если игрок поднялся выше (меньший Y)
        if (playerY < maxHeight) {
            maxHeight = playerY;
            System.out.println("NEW MAX HEIGHT: " + maxHeight);
        }

        // Камера следует за самой высокой точкой
        y = maxHeight - screenHeight / 2;

        //ystem.out.println("Camera: playerY=" + playerY + ", maxHeight=" + maxHeight + ", y=" + y);
    }

    public double getY() {
        return y;
    }

    public double worldToScreenY(double worldY) {
        return worldY - y;
    }
}