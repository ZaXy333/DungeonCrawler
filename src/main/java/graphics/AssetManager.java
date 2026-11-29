package graphics;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class AssetManager {

    private BufferedImage spriteSheet;

    public BufferedImage floorTile;
    public BufferedImage wallTile;
    public BufferedImage spikeTile;
    public BufferedImage swordProjectile;

    public BufferedImage[] playerIdle;
    public BufferedImage[] playerRun;

    public BufferedImage[] enemyIdle;
    public BufferedImage[] enemyRun;

    public AssetManager() {
        loadSpriteSheet("/sprites/dungeon.png");
        cropAssets();
    }

    private void loadSpriteSheet(String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) {
                spriteSheet = ImageIO.read(is);
            } else {
                System.err.println("Brak pliku " + path + " - używam tekstur zastępczych.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cropAssets() {
        playerIdle = new BufferedImage[4];
        playerRun = new BufferedImage[4];
        enemyIdle = new BufferedImage[4];
        enemyRun = new BufferedImage[4];

        if (spriteSheet != null) {
            floorTile = spriteSheet.getSubimage(16, 64, 16, 16);
            wallTile = spriteSheet.getSubimage(32, 16, 16, 16);
            spikeTile = spriteSheet.getSubimage(32, 192, 16, 16);
            swordProjectile = spriteSheet.getSubimage(320, 16, 16, 22);

            for (int i = 0; i < 4; i++) {
                playerIdle[i] = spriteSheet.getSubimage(128 + (i * 16), 100, 16, 28);
                playerRun[i] = spriteSheet.getSubimage(192 + (i * 16), 100, 16, 28);

                // Szkielet (16x16 px) z prawej sekcji arkusza
                enemyIdle[i] = spriteSheet.getSubimage(368 + (i * 16), 128, 16, 16);
                enemyRun[i] = spriteSheet.getSubimage(432 + (i * 16), 128, 16, 16);
            }
        } else {
            floorTile = createPlaceholder(16, 16, new Color(45, 48, 58), new Color(38, 40, 48));
            wallTile = createPlaceholder(16, 16, new Color(90, 95, 110), new Color(60, 64, 75));
            spikeTile = createPlaceholder(16, 16, new Color(180, 60, 60), new Color(45, 48, 58));
            swordProjectile = createPlaceholder(16, 22, Color.CYAN, Color.WHITE);

            for (int i = 0; i < 4; i++) {
                playerIdle[i] = createPlaceholder(16, 28, new Color(70, 170, 230), Color.WHITE);
                playerRun[i] = createPlaceholder(16, 28, new Color(90, 200, 255), Color.YELLOW);
                enemyIdle[i] = createPlaceholder(16, 16, new Color(210, 70, 70), Color.WHITE);
                enemyRun[i] = createPlaceholder(16, 16, new Color(240, 90, 90), Color.ORANGE);
            }
        }
    }

    private BufferedImage createPlaceholder(int w, int h, Color fill, Color border) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(fill);
        g.fillRect(0, 0, w, h);
        g.setColor(border);
        g.drawRect(0, 0, w - 1, h - 1);
        g.dispose();
        return img;
    }
}