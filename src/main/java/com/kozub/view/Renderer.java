package com.kozub.view;

import com.kozub.model.Platform;
import com.kozub.model.PlatformManager;
import com.kozub.model.Player;
import com.kozub.model.World;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.InputStream;
import java.util.List;

public class Renderer {
    private static final double BG_SCALE = 0.025;

    private Canvas canvas;
    private GraphicsContext gc;
    private double width;
    private double height;
    private Image playerSprite;
    private Image BG;
    private Image PLAT_form;
    private Image BREAK_PLAT;



    public Renderer(double width, double height) {
        this.width = width;
        this.height = height;
        this.canvas = new Canvas(width, height);
        this.gc = canvas.getGraphicsContext2D();
        this.playerSprite = loadPlayerSprite();
        this.BG = load_bg();
        this.PLAT_form = load_platform();
        this.BREAK_PLAT = load_break_platform();
    }

    public Canvas getCanvas() {
        return canvas;
    }
    public void draw(World world) {
        gc.clearRect(0, 0, width, height);
        drawBackground();
        Camera cam = world.getCamera();
        PlatformManager platformManager = world.getPlatformManager();
        drawPlatforms(platformManager, cam);
        Player player = world.getPlayer();
        drawPlayer(player, cam);
        drawScores(world);
        if (world.isGameOver()) {
            drawGameOver(world);
        }
    }

    public void drawBackground() {
        gc.setFill(Color.rgb(0, 0, 0));
        gc.fillRect(0, 0, width, height);

        if (BG != null) {
            double tileW = Math.max(1.0, BG.getWidth() * BG_SCALE);
            double tileH = Math.max(1.0, BG.getHeight() * BG_SCALE);
            for (int i = 0; i < 50; i++) {
                double x = (i * 131) % width;      // фиксированные позиции
                double y = (i * 253) % height;
                gc.drawImage(BG, x, y, tileW, tileH);
            }
            return;
        }

        gc.setFill(Color.WHITE);
        for (int i = 0; i < 50; i++) {
            double x = (i * 131) % width;      // фиксированные позиции
            double y = (i * 253) % height;
            gc.fillOval(x, y, 2, 2);
        }
    }
    public void drawPlayer(Player player, Camera camera) {
        double screenY = camera.worldToScreenY(player.getY());
        double pl_X = player.getX();
        double pl_Y = screenY;

        if (playerSprite != null) {
            gc.drawImage(playerSprite, pl_X, pl_Y, player.getWidth(), player.getHeight());
            return;
        }

        double eyeSize = player.getWidth() * 0.15;
        gc.setFill(Color.rgb(50, 50, 30));
        gc.setFill(Color.WHITE);   // белки потом чёрные зрачки

        gc.fillRect(pl_X, pl_Y, player.getWidth(),  player.getHeight());

        gc.fillOval(pl_X + player.getWidth() * 0.2, pl_Y + player.getHeight() * 0.25,eyeSize, eyeSize);
        gc.fillOval(pl_X + player.getWidth() * 0.6, pl_Y + player.getHeight() * 0.27,eyeSize, eyeSize);

        gc.setFill(Color.BLACK);
        double pupilSize = eyeSize * 0.5;
        gc.fillOval(pl_X + player.getWidth() * 0.22,
                pl_Y + player.getHeight() * 0.22,
                pupilSize, pupilSize);
        gc.fillOval(pl_X + player.getWidth() * 0.62,
                pl_Y + player.getHeight() * 0.22,
                pupilSize, pupilSize);
    }

    public static Image loadPlayerSprite() {
        String[] candidatePaths = {"/tur.png"};

        for (String path : candidatePaths) {
            try (InputStream stream = Renderer.class.getResourceAsStream(path)) {
                if (stream == null) {
                    continue;
                }

                Image image = new Image(stream);
                if (image.isError() || image.getWidth() <= 0 || image.getHeight() <= 0) {
                    continue;
                }

                return image;
            } catch (Exception e) {
                // ignore and try next
            }
        }

        return null;
    }

    public static Image load_bg() {
        String[] candidatePaths = {"/plat_5.png"};

        for (String path : candidatePaths) {
            try (InputStream stream = Renderer.class.getResourceAsStream(path)) {
                if (stream == null) {
                    continue;
                }

                Image image = new Image(stream);
                if (image.isError() || image.getWidth() <= 0 || image.getHeight() <= 0) {
                    continue;
                }

                return image;
            } catch (Exception e) {
                // ignore and try next
            }
        }

        return null;
    }

    public static Image load_break_platform() {
        String[] candidatePaths = {"/break.png"};

        for (String path : candidatePaths) {
            try (InputStream stream = Renderer.class.getResourceAsStream(path)) {
                if (stream == null) {
                    continue;
                }

                Image image = new Image(stream);
                if (image.isError() || image.getWidth() <= 0 || image.getHeight() <= 0) {
                    continue;
                }

                return cropTransparentBorders(image);
            } catch (Exception e) {
                // ignore and try next
            }
        }

        return null;
    }

    public static Image load_platform() {
        String[] candidatePaths = {"/plat.png"};

        for (String path : candidatePaths) {
            try (InputStream stream = Renderer.class.getResourceAsStream(path)) {
                if (stream == null) {
                    continue;
                }

                Image image = new Image(stream);
                if (image.isError() || image.getWidth() <= 0 || image.getHeight() <= 0) {
                    continue;
                }

                return cropTransparentBorders(image);
            } catch (Exception e) {
                // ignore and try next
            }
        }

        return null;
    }

    private static Image cropTransparentBorders(Image source) {
        PixelReader reader = source.getPixelReader();
        if (reader == null) {
            return source;
        }

        int width = (int) Math.round(source.getWidth());
        int height = (int) Math.round(source.getHeight());
        if (width <= 0 || height <= 0) {
            return source;
        }

        int minX = width;
        int minY = height;
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int argb = reader.getArgb(x, y);
                int alpha = (argb >>> 24) & 0xFF;
                if (alpha == 0) {
                    continue;
                }

                if (x < minX) minX = x;
                if (y < minY) minY = y;
                if (x > maxX) maxX = x;
                if (y > maxY) maxY = y;
            }
        }

        if (maxX < minX || maxY < minY) {
            return source;
        }

        int croppedW = maxX - minX + 1;
        int croppedH = maxY - minY + 1;

        // Avoid creating a new image if there is nothing to crop.
        if (croppedW == width && croppedH == height) {
            return source;
        }

        return new WritableImage(reader, minX, minY, croppedW, croppedH);
    }


    public void drawPlatforms(PlatformManager platformManager, Camera camera) {
        List<Platform> platform = platformManager.getPlatforms();
        for (Platform plat : platform) {
            double screenY = camera.worldToScreenY(plat.getY());
            // IF ПЛАТФОРМА СЛОМАНА
            if (screenY + plat.getHeight() > 0 && screenY < height) {
                if (!plat.isSolid()) {
                    continue;
                }
                if(plat.getBreakAfter()) {
                    gc.drawImage(BREAK_PLAT, plat.getX(), screenY, plat.getWidth(), plat.getHeight());

                }
                else if (PLAT_form != null) {
                    gc.drawImage(PLAT_form, plat.getX(), screenY, plat.getWidth(), plat.getHeight());
                } else {
                    gc.setFill(Color.BROWN);
                    gc.fillRect(plat.getX(), screenY, plat.getWidth(), plat.getHeight());
                }
            }
        }
    }

    public void drawScores(World world) {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        double scores = world.getScore();
        gc.fillText("Scores: " + scores, 10, 40);    }

    public void drawGameOver(World world) {
        int scores = world.getScore();
        gc.setFill(Color.RED);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        gc.fillText("GAME OVER", width / 2 - 80, height / 2);
        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        gc.fillText("Score: " + scores, width / 2 - 40, height / 2 + 40);
        gc.fillText("Press R to restart", width / 2 - 70, height / 2 + 80);
    }
}