package entities;

import graphics.AssetManager;
import world.LevelMap;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Enemy extends Entity {

    private final LevelMap levelMap;
    private final Player targetPlayer;
    private final Random random = new Random();

    private double patrolDx = 0;
    private double patrolDy = 0;
    private int patrolTimer = 0;
    private int attackCooldown = 0;

    public Enemy(double x, double y, AssetManager assets, LevelMap levelMap, Player targetPlayer, int maxHp) {
        super(x, y, 28, 28, 1.7, maxHp);
        this.idleFrames = assets.enemyIdle;
        this.runFrames = assets.enemyRun;
        this.levelMap = levelMap;
        this.targetPlayer = targetPlayer;
    }

    @Override
    public void update() {
        if (attackCooldown > 0) {
            attackCooldown--;
        }

        double distX = targetPlayer.getCenterX() - getCenterX();
        double distY = targetPlayer.getCenterY() - getCenterY();
        double distance = Math.sqrt(distX * distX + distY * distY);

        double moveX = 0;
        double moveY = 0;

        // AI Stan 1: Pościg za graczem (zasięg detekcji 220 px)
        if (distance < 220 && distance > 4) {
            moveX = (distX / distance) * speed;
            moveY = (distY / distance) * speed;
        }
        // AI Stan 2: Swobodny patrol po podziemiach
        else {
            patrolTimer--;
            if (patrolTimer <= 0) {
                patrolTimer = 45 + random.nextInt(60);
                int dir = random.nextInt(5); // 0-3 ruch w kierunkach, 4 postój
                patrolDx = (dir == 0) ? 1 : (dir == 1) ? -1 : 0;
                patrolDy = (dir == 2) ? 1 : (dir == 3) ? -1 : 0;
            }
            moveX = patrolDx * (speed * 0.6);
            moveY = patrolDy * (speed * 0.6);
        }

        if (moveX > 0.1) facingRight = true;
        if (moveX < -0.1) facingRight = false;

        boolean isMoving = (Math.abs(moveX) > 0.05 || Math.abs(moveY) > 0.05);

        moveWithCollision(moveX, 0);
        moveWithCollision(0, moveY);

        // Atak wręcz przy zetknięciu z graczem
        if (getBounds().intersects(targetPlayer.getBounds()) && attackCooldown == 0) {
            targetPlayer.takeDamage(12);
            attackCooldown = 45; // 0.75 sekundy przerwy między ciosami
        }

        updateAnimation(isMoving);
    }

    private void moveWithCollision(double dx, double dy) {
        double nextX = x + dx;
        double nextY = y + dy;

        Rectangle futureBounds = new Rectangle((int) nextX + 4, (int) nextY + 4, width - 8, height - 8);
        if (!collidesWithWall(futureBounds)) {
            x = nextX;
            y = nextY;
        } else {
            patrolTimer = 0; // Zmiana kierunku po odbiciu od ściany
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

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x + 4, (int) y + 4, width - 8, height - 8);
    }

    @Override
    public void draw(Graphics2D g2d) {
        BufferedImage sprite = runFrames[currentFrame % runFrames.length];

        if (facingRight) {
            g2d.drawImage(sprite, (int) x, (int) y, width, height, null);
        } else {
            g2d.drawImage(sprite, (int) x + width, (int) y, -width, height, null);
        }

        // Mini pasek zdrowia nad przeciwnikiem, jeśli otrzymał obrażenia
        if (hp < maxHp) {
            int barW = 24;
            int barX = (int) x + (width - barW) / 2;
            int barY = (int) y - 6;
            g2d.setColor(Color.BLACK);
            g2d.fillRect(barX, barY, barW, 4);
            g2d.setColor(new Color(220, 50, 50));
            g2d.fillRect(barX, barY, (int) (barW * ((double) hp / maxHp)), 4);
        }
    }

    public boolean isDead() {
        return hp <= 0;
    }
}