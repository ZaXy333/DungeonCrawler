package entities;

import graphics.AssetManager;
import world.LevelMap;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Enemy extends Entity {

    public enum EnemyType {
        SKELETON(30, 30, 1.7, 50, 12, 100, 220),
        IMP(30, 38, 2.4, 35, 10, 120, 260),
        ORC(32, 40, 1.2, 95, 20, 200, 200),
        BOSS(60, 68, 1.45, 450, 25, 1000, 500);

        final int width;
        final int height;
        final double speed;
        final int baseHp;
        final int damage;
        final int scoreReward;
        final double aggroRange;

        EnemyType(int width, int height, double speed, int baseHp, int damage, int scoreReward, double aggroRange) {
            this.width = width;
            this.height = height;
            this.speed = speed;
            this.baseHp = baseHp;
            this.damage = damage;
            this.scoreReward = scoreReward;
            this.aggroRange = aggroRange;
        }
    }

    private final EnemyType type;
    private final LevelMap levelMap;
    private final Player targetPlayer;
    private final Random random = new Random();

    private double patrolDx = 0;
    private double patrolDy = 0;
    private int patrolTimer = 0;
    private int attackCooldown = 0;

    public Enemy(double x, double y, EnemyType type, AssetManager assets, LevelMap levelMap, Player targetPlayer, int level) {
        super(x, y, type.width, type.height, type.speed, type.baseHp + (level - 1) * (type == EnemyType.BOSS ? 150 : 12));
        this.type = type;
        this.levelMap = levelMap;
        this.targetPlayer = targetPlayer;

        switch (type) {
            case IMP -> {
                this.idleFrames = assets.impIdle;
                this.runFrames = assets.impRun;
            }
            case ORC -> {
                this.idleFrames = assets.orcIdle;
                this.runFrames = assets.orcRun;
            }
            case BOSS -> {
                this.idleFrames = assets.bossIdle;
                this.runFrames = assets.bossRun;
            }
            default -> {
                this.idleFrames = assets.skeletonIdle;
                this.runFrames = assets.skeletonRun;
            }
        }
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

        // Pościg za graczem w zależności od zasięgu wzroku danego typu wroga
        if (distance < type.aggroRange && distance > 4) {
            moveX = (distX / distance) * speed;
            moveY = (distY / distance) * speed;
        } else {
            patrolTimer--;
            if (patrolTimer <= 0) {
                patrolTimer = 45 + random.nextInt(60);
                int dir = random.nextInt(5);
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

        if (getBounds().intersects(targetPlayer.getBounds()) && attackCooldown == 0) {
            targetPlayer.takeDamage(type.damage);
            attackCooldown = 45;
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
            patrolTimer = 0;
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

        // Pasek zdrowia (Boss ma zawsze widoczny większy pasek; zwykli wrogowie po otrzymaniu obrażeń)
        if (type == EnemyType.BOSS || hp < maxHp) {
            int barW = (type == EnemyType.BOSS) ? 64 : 26;
            int barH = (type == EnemyType.BOSS) ? 7 : 4;
            int barX = (int) x + (width - barW) / 2;
            int barY = (int) y - 9;

            g2d.setColor(Color.BLACK);
            g2d.fillRect(barX, barY, barW, barH);

            g2d.setColor(type == EnemyType.BOSS ? new Color(255, 180, 0) : new Color(220, 50, 50));
            g2d.fillRect(barX, barY, (int) (barW * ((double) hp / maxHp)), barH);

            if (type == EnemyType.BOSS) {
                g2d.setColor(Color.WHITE);
                g2d.drawRect(barX, barY, barW, barH);
            }
        }
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public int getScoreReward() {
        return type.scoreReward;
    }

    public EnemyType getType() {
        return type;
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(maxHp, hp));
    }
}