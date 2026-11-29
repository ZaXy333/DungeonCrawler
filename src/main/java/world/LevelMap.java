package world;

import graphics.AssetManager;
import java.awt.Graphics2D;
import java.util.Random;

public class LevelMap {

    public static final int TILE_SIZE = 32; // Skalujemy kafelki 16x16 do 32x32 px
    public static final int COLS = 25;      // 25 * 32 = 800 px szerokości
    public static final int ROWS = 18;      // 18 * 32 = 576 px wysokości

    // 0 = podłoga, 1 = ściana (kolizja), 2 = pułapka (kolce)
    private final int[][] mapGrid;
    private final AssetManager assets;

    public LevelMap(AssetManager assets) {
        this.assets = assets;
        this.mapGrid = new int[ROWS][COLS];
        generateLevel();
    }

    public void generateLevel() {
        Random random = new Random();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                // Zewnętrzne mury podziemi
                if (row == 0 || row == ROWS - 1 || col == 0 || col == COLS - 1) {
                    mapGrid[row][col] = 1;
                }
                // Bezpieczna strefa spawnu gracza w lewym górnym rogu (wiersze 1-3, kolumny 1-3)
                else if (row <= 3 && col <= 3) {
                    mapGrid[row][col] = 0;
                }
                // Proceduralne rozmieszczanie filarów i pułapek
                else {
                    int roll = random.nextInt(100);
                    if (roll < 12) {
                        mapGrid[row][col] = 1; // 12% szans na wewnętrzną ścianę/filar
                    } else if (roll < 17) {
                        mapGrid[row][col] = 2; // 5% szans na pułapkę
                    } else {
                        mapGrid[row][col] = 0; // Podłoga
                    }
                }
            }
        }
    }

    public void draw(Graphics2D g2d) {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int x = col * TILE_SIZE;
                int y = row * TILE_SIZE;

                // Najpierw podłoga
                g2d.drawImage(assets.floorTile, x, y, TILE_SIZE, TILE_SIZE, null);

                // Następnie ściany lub pułapki
                int tileType = mapGrid[row][col];
                if (tileType == 1) {
                    g2d.drawImage(assets.wallTile, x, y, TILE_SIZE, TILE_SIZE, null);
                } else if (tileType == 2) {
                    g2d.drawImage(assets.spikeTile, x, y, TILE_SIZE, TILE_SIZE, null);
                }
            }
        }
    }

    public int getTileAt(int col, int row) {
        if (row < 0 || row >= ROWS || col < 0 || col >= COLS) {
            return 1; // Poza mapą traktujemy jak ścianę
        }
        return mapGrid[row][col];
    }

    public String serializeGrid() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                sb.append(mapGrid[row][col]);
                if (row < ROWS - 1 || col < COLS - 1) {
                    sb.append(",");
                }
            }
        }
        return sb.toString();
    }

    public void deserializeGrid(String data) {
        if (data == null || data.isEmpty()) return;
        String[] parts = data.split(",");
        int idx = 0;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                if (idx < parts.length) {
                    mapGrid[row][col] = Integer.parseInt(parts[idx++]);
                }
            }
        }
    }
}