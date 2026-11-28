package graphics;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class AssetManager {

    private BufferedImage spriteSheet;

    // Wycięte kafelki środowiska (16x16 px w oryginale)
    public BufferedImage floorTile;
    public BufferedImage wallTile;
    public BufferedImage spikeTile;

    // Klatki animacji gracza (rycerz - 4 klatki bezruchu, 4 klatki biegu)
    public BufferedImage[] playerIdle;
    public BufferedImage[] playerRun;

    public AssetManager() {
        loadSpriteSheet();
        cropAssets();
    }

    private void loadSpriteSheet() {
        try (InputStream is = getClass().getResourceAsStream("/sprites/dungeon.png")) {
            if (is != null) {
                spriteSheet = ImageIO.read(is);
                System.out.println("Załadowano spritesheet: " + "/sprites/dungeon.png");
            } else {
                System.err.println("Brak pliku " + "/sprites/dungeon.png" + " - używam tekstur zastępczych.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void cropAssets() {
        playerIdle = new BufferedImage[4];
        playerRun = new BufferedImage[4];

        floorTile = spriteSheet.getSubimage(16, 64, 16, 16);
        wallTile = spriteSheet.getSubimage(32, 16, 16, 16);
        spikeTile = spriteSheet.getSubimage(32, 192, 16, 16);

        for (int i = 0; i < 4; i++) {
            playerIdle[i] = spriteSheet.getSubimage(128 + (i * 16), 100, 16, 28);
            playerRun[i] = spriteSheet.getSubimage(192 + (i * 16), 100, 16, 28);
        }
    }
}