package entities;

import graphics.AssetManager;
import world.LevelMap;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Player extends Entity {

    private boolean up, down, left, right;
    private final LevelMap levelMap;
    private int invulnerabilityTimer = 0;

    public Player(double x, double y, AssetManager assets, LevelMap levelMap) {
        // Sprite rycerza w oryginale ma 16x28 px -> skalujemy 2x do 32x56 px (lub proporcjonalnie 28x48)
        super(x, y, 28, 48, 3.2, 100);
        this.idleFrames = assets.playerIdle;
        this.runFrames = assets.playerRun;
        this.levelMap = levelMap;
    }

    @Override
    public void update() {
        if (invulnerabilityTimer > 0) {
            invulnerabilityTimer--;
        }

        double dx = 0;
        double dy = 0;

        if (up) dy -= 1;
        if (down) dy += 1;
        if (left) {
            dx -= 1;
            facingRight = false;
        }
        if (right) {
            dx += 1;
            facingRight = true;
        }

        boolean isMoving = (dx != 0 || dy != 0);

        // Normalizacja wektora ruchu przy poruszaniu się po skosie
        if (dx != 0 && dy != 0) {
            double length = Math.sqrt(dx * dx + dy * dy);
            dx /= length;
            dy /= length;
        }

        // Osobna detekcja kolizji na osi X i Y umożliwia płynne ślizganie się wzdłuż ścian
        moveWithCollision(dx * speed, 0);
        moveWithCollision(0, dy * speed);

        checkTrapHazard();
        updateAnimation(isMoving);
    }

    private void moveWithCollision(double moveX, double moveY) {
        double nextX = x + moveX;
        double nextY = y + moveY;

        Rectangle futureBounds = new Rectangle(
                (int) nextX + 6,
                (int) nextY + height / 2,
                width - 12,
                height / 2 - 2
        );

        if (!collidesWithWall(futureBounds)) {
            x = nextX;
            y = nextY;
        }
    }

    private boolean collidesWithWall(Rectangle bounds) {
        int leftCol = bounds.x / LevelMap.TILE_SIZE;
        int rightCol = (bounds.x + bounds.width) / LevelMap.TILE_SIZE;
        int topRow = bounds.y / LevelMap.TILE_SIZE;
        int bottomRow = (bounds.y + bounds.height) / LevelMap.TILE_SIZE;

        for (int row = topRow; row <= bottomRow; row++) {
            for (int col = leftCol; col <= rightCol; col++) {
                if (levelMap.getTileAt(col, row) == 1) {
                    return true;
                }
            }
        }
        return false;
    }

    private void checkTrapHazard() {
        if (invulnerabilityTimer > 0) return;

        Rectangle bounds = getBounds();
        int centerCol = (bounds.x + bounds.width / 2) / LevelMap.TILE_SIZE;
        int centerRow = (bounds.y + bounds.height / 2) / LevelMap.TILE_SIZE;

        if (levelMap.getTileAt(centerCol, centerRow) == 2) {
            takeDamage(15);
            invulnerabilityTimer = 60; // 1 sekunda ochrony po wejściu na kolce
        }
    }

    @Override
    public void draw(Graphics2D g2d) {
        boolean isMoving = (up || down || left || right);
        BufferedImage[] frames = isMoving ? runFrames : idleFrames;
        BufferedImage sprite = frames[currentFrame % frames.length];

        Composite originalComposite = g2d.getComposite();
        // Efekt migania po otrzymaniu obrażeń
        if (invulnerabilityTimer > 0 && (invulnerabilityTimer / 5) % 2 == 0) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        }

        // Odbicie lustrzane w poziomie, gdy postać patrzy w lewo
        if (facingRight) {
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2d.drawImage(sprite, (int) x + width, (int) y, -width, height, null);
        }

        g2d.setComposite(originalComposite);
    }

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public void resetPosition(double startX, double startY) {
        this.x = startX;
        this.y = startY;
    }

    public void setUp(boolean up) { this.up = up; }
    public void setDown(boolean down) { this.down = down; }
    public void setLeft(boolean left) { this.left = left; }
    public void setRight(boolean right) { this.right = right; }
}