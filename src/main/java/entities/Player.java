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

    // Mechanika Staminy i Dasha
    private double stamina = 100.0;
    private final double maxStamina = 100.0;
    private static final double DASH_COST = 35.0;
    private static final double STAMINA_REGEN = 0.35;

    private int dashTimer = 0;
    private double dashDirX = 0;
    private double dashDirY = 0;
    private double prevX, prevY;

    // Permanentne ulepszenia z mikstur
    private double speedMultiplier = 1.0;
    private int bonusDamage = 0;

    public Player(double x, double y, AssetManager assets, LevelMap levelMap) {
        super(x, y, 28, 48, 3.2, 100);
        this.idleFrames = assets.playerIdle;
        this.runFrames = assets.playerRun;
        this.levelMap = levelMap;
        this.prevX = x;
        this.prevY = y;
    }

    public boolean tryDash() {
        if (dashTimer > 0 || stamina < DASH_COST) {
            return false;
        }

        stamina -= DASH_COST;
        dashTimer = 10;
        invulnerabilityTimer = Math.max(invulnerabilityTimer, 12);

        double dx = 0;
        double dy = 0;
        if (up) dy -= 1;
        if (down) dy += 1;
        if (left) dx -= 1;
        if (right) dx += 1;

        if (dx != 0 || dy != 0) {
            double len = Math.sqrt(dx * dx + dy * dy);
            dashDirX = dx / len;
            dashDirY = dy / len;
        } else {
            dashDirX = facingRight ? 1.0 : -1.0;
            dashDirY = 0.0;
        }

        return true;
    }

    @Override
    public void update() {
        prevX = x;
        prevY = y;

        if (invulnerabilityTimer > 0) {
            invulnerabilityTimer--;
        }

        if (dashTimer == 0 && stamina < maxStamina) {
            stamina = Math.min(maxStamina, stamina + STAMINA_REGEN);
        }

        if (dashTimer > 0) {
            dashTimer--;
            double dashSpeed = speed * speedMultiplier * 3.2;
            moveWithCollision(dashDirX * dashSpeed, 0);
            moveWithCollision(0, dashDirY * dashSpeed);
            updateAnimation(true);
            return;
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

        if (dx != 0 && dy != 0) {
            double length = Math.sqrt(dx * dx + dy * dy);
            dx /= length;
            dy /= length;
        }

        double currentSpeed = speed * speedMultiplier;
        moveWithCollision(dx * currentSpeed, 0);
        moveWithCollision(0, dy * currentSpeed);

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
        if (invulnerabilityTimer > 0 || dashTimer > 0) return;

        Rectangle bounds = getBounds();
        int centerCol = (bounds.x + bounds.width / 2) / LevelMap.TILE_SIZE;
        int centerRow = (bounds.y + bounds.height / 2) / LevelMap.TILE_SIZE;

        if (levelMap.getTileAt(centerCol, centerRow) == 2) {
            takeDamage(15);
            invulnerabilityTimer = 60;
        }
    }

    @Override
    public void draw(Graphics2D g2d) {
        boolean isMoving = (up || down || left || right || dashTimer > 0);
        BufferedImage[] frames = isMoving ? runFrames : idleFrames;
        BufferedImage sprite = frames[currentFrame % frames.length];

        Composite originalComposite = g2d.getComposite();

        if (dashTimer > 0) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
            drawSprite(g2d, sprite, prevX, prevY);
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
        } else if (invulnerabilityTimer > 0 && (invulnerabilityTimer / 5) % 2 == 0) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
        }

        drawSprite(g2d, sprite, x, y);
        g2d.setComposite(originalComposite);
    }

    private void drawSprite(Graphics2D g2d, BufferedImage sprite, double drawX, double drawY) {
        if (facingRight) {
            g2d.drawImage(sprite, (int) drawX, (int) drawY, width, height, null);
        } else {
            g2d.drawImage(sprite, (int) drawX + width, (int) drawY, -width, height, null);
        }
    }

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(maxHp, hp));
    }

    public void resetPosition(double startX, double startY) {
        this.x = startX;
        this.y = startY;
        this.prevX = startX;
        this.prevY = startY;
    }

    public void applyPotion(Potion.PotionType type) {
        switch (type) {
            case RED -> heal(30);
            case BLUE -> stamina = Math.min(maxStamina, stamina + 60.0);
            case GREEN -> speedMultiplier += 0.10;
            case YELLOW -> bonusDamage += 10;
        }
    }

    public int getAttackDamage() {
        return 25 + bonusDamage;
    }

    public int getSpeedBonusPercent() {
        return (int) Math.round((speedMultiplier - 1.0) * 100);
    }

    public int getBonusDamage() {
        return bonusDamage;
    }

    public void setUpgrades(double speedMultiplier, int bonusDamage) {
        this.speedMultiplier = speedMultiplier;
        this.bonusDamage = bonusDamage;
    }

    public double getSpeedMultiplier() {
        return speedMultiplier;
    }

    public double getStamina() { return stamina; }
    public double getMaxStamina() { return maxStamina; }

    public void setUp(boolean up) { this.up = up; }
    public void setDown(boolean down) { this.down = down; }
    public void setLeft(boolean left) { this.left = left; }
    public void setRight(boolean right) { this.right = right; }
}