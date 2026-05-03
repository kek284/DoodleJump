package com.kozub.model;

public class Platform {
    private double x;
    private double y;
    private double width, height;
    private boolean isSolid;
    private boolean breakAfterFirstLand;

    public Platform (double x, double y, double width, double height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.isSolid = true;
        this.breakAfterFirstLand = false;
    }
    public Platform() {
        this(0.0,0.0,60.0,15.0);
    }
    public double getX() {
        return x;
    }
    public double getY() {
        return y;
    }
    public double getWidth() {
        return width;
    }
    public double getHeight() {
        return height;
    }
    public boolean isSolid() {
        return isSolid;
    }

    public void setBreakAfterFirstLand(boolean breakAfterFirstLand) {
        this.breakAfterFirstLand = breakAfterFirstLand;
    };
    public void onLanded() {
        if (breakAfterFirstLand) {
            isSolid = false;
        }
    }
    public boolean getBreakAfter() { return breakAfterFirstLand;}

    public boolean canOnLand() {
        return isSolid;
    }





}
