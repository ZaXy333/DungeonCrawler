package graphics;

import entities.Player;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Stroke;

public class HudRenderer {

    public void draw(Graphics2D g2d, Player player, int score, int level, Point mousePos, int canvasWidth, int canvasHeight) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Pasek zdrowia gracza w lewym górnym rogu (kształty geometryczne i wypełnienia)
        int barX = 16;
        int barY = 14;
        int barWidth = 180;
        int barHeight = 20;

        // Półprzezroczyste tło panelu HUD
        g2d.setColor(new Color(15, 15, 20, 200));
        g2d.fillRoundRect(10, 8, 360, 32, 10, 10);
        g2d.setColor(new Color(120, 125, 140));
        g2d.drawRoundRect(10, 8, 360, 32, 10, 10);

        // Tło paska HP
        g2d.setColor(new Color(60, 20, 20));
        g2d.fillRoundRect(barX, barY, barWidth, barHeight, 6, 6);

        // Wypełnienie aktualnego HP
        double hpRatio = (double) player.getHp() / player.getMaxHp();
        int currentBarWidth = (int) (barWidth * hpRatio);
        g2d.setColor(hpRatio > 0.3 ? new Color(210, 50, 50) : new Color(255, 120, 0));
        g2d.fillRoundRect(barX, barY, currentBarWidth, barHeight, 6, 6);

        // Ramka paska HP
        g2d.setColor(Color.WHITE);
        g2d.drawRoundRect(barX, barY, barWidth, barHeight, 6, 6);

        // Tekst na pasku HP i statystyki
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("HP: " + player.getHp() + " / " + player.getMaxHp(), barX + 52, barY + 15);
        g2d.drawString("Poziom: " + level + "   |   Punkty: " + score, barX + barWidth + 16, barY + 15);

        // Dolny pasek podpowiedzi
        g2d.setColor(new Color(200, 205, 215));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2d.drawString("Ruch: WSAD / Strzałki   |   Rzut mieczem: Lewy przycisk myszy (LPM)", 15, canvasHeight - 8);

        // Celownik na pozycji kursora (okrąg + krzyżyk z linii)
        if (mousePos != null) {
            Stroke oldStroke = g2d.getStroke();
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.setColor(new Color(255, 220, 80, 220));

            int mx = mousePos.x;
            int my = mousePos.y;
            g2d.drawOval(mx - 8, my - 8, 16, 16);
            g2d.drawLine(mx - 12, my, mx + 12, my);
            g2d.drawLine(mx, my - 12, mx, my + 12);

            g2d.setStroke(oldStroke);
        }
    }
}