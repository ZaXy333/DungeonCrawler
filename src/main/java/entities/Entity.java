package entities;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public abstract class Entity {

    protected double x;
    protected double y;
    protected int width;
    protected int height;
    protected double speed;

    protected int maxHp;
    protected int hp;

    protected boolean facingRight = true;
    protected BufferedImage[] idleFrames;
    protected BufferedImage[] runFrames;
    protected int currentFrame = 0;
    protected int animationTick = 0;
    protected int animationSpeed = 8; // Zmiana klatki co 8 cykli Timera (~7.5 razy/sek)

    public Entity(double x, double y, int width, int height, double speed, int maxHp) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    public abstract void update();

    public abstract void draw(Graphics2D g2d);

    public Rectangle getBounds() {
        return new Rectangle(
                (int) x + 6,
                (int) y + height / 2,
                width - 12,
                height / 2 - 2
        );
    }

    protected void updateAnimation(boolean isMoving) {
        animationTick++;
        if (animationTick >= animationSpeed) {
            animationTick = 0;
            BufferedImage[] activeFrames = isMoving ? runFrames : idleFrames;
            if (activeFrames != null && activeFrames.length > 0) {
                currentFrame = (currentFrame + 1) % activeFrames.length;
            }
        }
    }

    public double getX() { return x; }
    public double getY() { return y; }
    public double getCenterX() { return x + width / 2.0; }
    public double getCenterY() { return y + height / 2.0; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }
}