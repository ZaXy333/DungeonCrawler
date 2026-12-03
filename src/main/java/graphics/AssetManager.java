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

    // 3 typy zwykłych przeciwników + Boss
    public BufferedImage[] skeletonIdle, skeletonRun;
    public BufferedImage[] impIdle, impRun;
    public BufferedImage[] orcIdle, orcRun;
    public BufferedImage[] bossIdle, bossRun;
    public BufferedImage potionRed;
    public BufferedImage potionBlue;
    public BufferedImage potionGreen;
    public BufferedImage potionYellow;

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
        skeletonIdle = new BufferedImage[4];
        skeletonRun = new BufferedImage[4];
        impIdle = new BufferedImage[4];
        impRun = new BufferedImage[4];
        orcIdle = new BufferedImage[4];
        orcRun = new BufferedImage[4];
        bossIdle = new BufferedImage[4];
        bossRun = new BufferedImage[4];

        if (spriteSheet != null) {
            floorTile = spriteSheet.getSubimage(16, 64, 16, 16);
            wallTile = spriteSheet.getSubimage(32, 16, 16, 16);
            spikeTile = spriteSheet.getSubimage(64, 192, 16, 16);
            swordProjectile = spriteSheet.getSubimage(336, 9, 16, 21);

            potionRed = spriteSheet.getSubimage(288, 336, 16, 16);
            potionBlue = spriteSheet.getSubimage(304, 336, 16, 16);
            potionGreen = spriteSheet.getSubimage(320, 336, 16, 16);
            potionYellow = spriteSheet.getSubimage(336, 336, 16, 16);

            for (int i = 0; i < 4; i++) {
                // Gracz (Rycerz 16x28)
                playerIdle[i] = spriteSheet.getSubimage(128 + (i * 16), 100, 16, 28);
                playerRun[i] = spriteSheet.getSubimage(192 + (i * 16), 100, 16, 28);

                // 1. Pełny biały Szkielet z żebrami i nogami (16x16) - linijka y = 88..104
                skeletonIdle[i] = spriteSheet.getSubimage(368 + (i * 16), 88, 16, 16);
                skeletonRun[i] = spriteSheet.getSubimage(432 + (i * 16), 88, 16, 16);

                // 2. Pełny Demon / Chort z rogami (16x20) - linijka y = 276..296
                impIdle[i] = spriteSheet.getSubimage(368 + (i * 16), 276, 16, 20);
                impRun[i] = spriteSheet.getSubimage(432 + (i * 16), 276, 16, 20);

                // 3. Pełny Ork Wojownik (16x20) - linijka y = 180..200
                orcIdle[i] = spriteSheet.getSubimage(368 + (i * 16), 180, 16, 20);
                orcRun[i] = spriteSheet.getSubimage(432 + (i * 16), 180, 16, 20);

                // 4. Boss - Wielki Ogr (32x36) - lewy dolny róg arkusza, y = 380
                bossIdle[i] = spriteSheet.getSubimage(16 + (i * 32), 380, 32, 36);
                bossRun[i] = spriteSheet.getSubimage(144 + (i * 32), 380, 32, 36);
            }
        } else {
            floorTile = createPlaceholder(16, 16, new Color(45, 48, 58), new Color(38, 40, 48));
            wallTile = createPlaceholder(16, 16, new Color(90, 95, 110), new Color(60, 64, 75));
            spikeTile = createPlaceholder(16, 16, new Color(180, 60, 60), new Color(45, 48, 58));
            swordProjectile = createPlaceholder(16, 22, Color.CYAN, Color.WHITE);

            for (int i = 0; i < 4; i++) {
                playerIdle[i] = createPlaceholder(16, 28, new Color(70, 170, 230), Color.WHITE);
                playerRun[i] = createPlaceholder(16, 28, new Color(90, 200, 255), Color.YELLOW);
                skeletonIdle[i] = skeletonRun[i] = createPlaceholder(16, 16, Color.LIGHT_GRAY, Color.WHITE);
                impIdle[i] = impRun[i] = createPlaceholder(16, 16, Color.RED, Color.YELLOW);
                orcIdle[i] = orcRun[i] = createPlaceholder(16, 23, new Color(60, 150, 60), Color.BLACK);
                bossIdle[i] = bossRun[i] = createPlaceholder(32, 36, new Color(150, 40, 180), Color.RED);
                potionRed = createPlaceholder(16, 16, Color.RED, Color.WHITE);
                potionBlue = createPlaceholder(16, 16, Color.CYAN, Color.WHITE);
                potionGreen = createPlaceholder(16, 16, Color.GREEN, Color.WHITE);
                potionYellow = createPlaceholder(16, 16, Color.YELLOW, Color.WHITE);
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