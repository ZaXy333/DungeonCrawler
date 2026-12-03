package entities;

import graphics.AssetManager;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public class Potion {

    public enum PotionType {
        RED,    // Leczenie HP
        BLUE,   // Regeneracja staminy (many do dasha)
        GREEN,  // Zwiększenie prędkości ruchu (8s)
        YELLOW  // Zwiększenie obrażeń (8s)
    }

    private final double x;
    private final double y;
    private final int size = 24;
    private final PotionType type;
    private final BufferedImage sprite;

    private int lifeTimer = 900; // 15 sekund (przy 60 FPS)
    private double bobTick = 0;

    public Potion(double x, double y, PotionType type, AssetManager assets) {
        this.x = x;
        this.y = y;
        this.type = type;

        this.sprite = switch (type) {
            case RED -> assets.potionRed;
            case BLUE -> assets.potionBlue;
            case GREEN -> assets.potionGreen;
            case YELLOW -> assets.potionYellow;
        };
    }

    public void update() {
        lifeTimer--;
        bobTick += 0.1;
    }

    public void draw(Graphics2D g2d) {
        Composite oldComposite = g2d.getComposite();

        // Miganie w ostatnich 3 sekundach przed zniknięciem
        if (lifeTimer < 180 && (lifeTimer / 6) % 2 == 0) {
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
        }

        int offsetY = (int) (Math.sin(bobTick) * 3.0);
        g2d.drawImage(sprite, (int) x, (int) y + offsetY, size, size, null);

        g2d.setComposite(oldComposite);
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, size, size);
    }

    public boolean isExpired() {
        return lifeTimer <= 0;
    }

    public PotionType getType() {
        return type;
    }
}