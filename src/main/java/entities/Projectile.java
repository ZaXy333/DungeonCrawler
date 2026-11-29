package entities;

import world.LevelMap;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

public class Projectile {
    private double x;
    private double y;
    private final double vx;
    private final double vy;
    private final double angle;
    private final int width = 20;
    private final int height = 28;
    private final int damage = 25;
    private boolean active = true;

    private final BufferedImage sprite;

    public Projectile(double startX, double startY, double targetX, double targetY, BufferedImage sprite) {
        this.x = startX - width / 2.0;
        this.y = startY - height / 2.0;
        this.sprite = sprite;

        // Obliczenie kąta kierunku lotu w radianach
        this.angle = Math.atan2(targetY - startY, targetX - startX);
        double speed = 7.5;
        this.vx = Math.cos(angle) * speed;
        this.vy = Math.sin(angle) * speed;
    }

    public void update(LevelMap levelMap){
        x += vx;
        y += vy;

        int centerCol = (int) (x + width / 2.0) / LevelMap.TILE_SIZE;
        int centerRow = (int) (y + height / 2.0) / LevelMap.TILE_SIZE;

        if (levelMap.getTileAt(centerCol, centerRow) == 1) {
            active = false;
        }
    }

    public void draw(Graphics2D g2d) {
        AffineTransform oldTransform = g2d.getTransform();

        double centerX = x + width / 2.0;
        double centerY = y + height / 2.0;

        // Obrót układu współrzędnych wokół środka pocisku (+90 stopni, bo sprite patrzy w górę)
        g2d.rotate(angle + Math.PI / 2.0, centerX, centerY);
        g2d.drawImage(sprite, (int) x, (int) y, width, height, null);

        g2d.setTransform(oldTransform);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x + 4, (int) y + 4, width - 8, height - 8);
    }

    public boolean isActive() { return active; }
    public void deactivate() { this.active = false; }
    public int getDamage() { return damage; }

}
