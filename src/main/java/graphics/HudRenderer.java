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

    public void draw(Graphics2D g2d, Player player, int score, int level, int enemiesLeft, Point mousePos, int canvasWidth, int canvasHeight) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Panel HUD w lewym górnym rogu (HP + Stamina + statystyki)
        int barX = 16;
        int hpBarY = 13;
        int staminaBarY = 33;
        int barWidth = 180;
        int hpBarHeight = 16;
        int staminaBarHeight = 10;

        g2d.setColor(new Color(15, 15, 20, 215));
        g2d.fillRoundRect(10, 8, 470, 42, 10, 10);
        g2d.setColor(new Color(120, 125, 140));
        g2d.drawRoundRect(10, 8, 470, 42, 10, 10);

        // Pasek HP (czerwony)
        g2d.setColor(new Color(60, 20, 20));
        g2d.fillRoundRect(barX, hpBarY, barWidth, hpBarHeight, 5, 5);

        double hpRatio = (double) player.getHp() / player.getMaxHp();
        g2d.setColor(hpRatio > 0.3 ? new Color(210, 50, 50) : new Color(255, 120, 0));
        g2d.fillRoundRect(barX, hpBarY, (int) (barWidth * hpRatio), hpBarHeight, 5, 5);

        g2d.setColor(Color.WHITE);
        g2d.drawRoundRect(barX, hpBarY, barWidth, hpBarHeight, 5, 5);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        g2d.drawString("HP: " + player.getHp() + " / " + player.getMaxHp(), barX + 54, hpBarY + 12);

        // Pasek Staminy (niebieski)
        g2d.setColor(new Color(18, 35, 65));
        g2d.fillRoundRect(barX, staminaBarY, barWidth, staminaBarHeight, 4, 4);

        double staminaRatio = player.getStamina() / player.getMaxStamina();
        g2d.setColor(staminaRatio >= 0.35 ? new Color(55, 155, 245) : new Color(90, 115, 150));
        g2d.fillRoundRect(barX, staminaBarY, (int) (barWidth * staminaRatio), staminaBarHeight, 4, 4);

        g2d.setColor(new Color(180, 215, 255));
        g2d.drawRoundRect(barX, staminaBarY, barWidth, staminaBarHeight, 4, 4);

        // Statystyki obok pasków
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("Poziom: " + level + "  |  Wrogowie: " + enemiesLeft + "  |  Wynik: " + score, barX + barWidth + 14, 33);

        // 2. Dolny pasek podpowiedzi
        g2d.setColor(new Color(200, 205, 215));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("Ruch: WSAD  |  Dash: Spacja  |  Rzut mieczem: LPM  |  Dźwięk: M  |  Pauza: ESC", 15, canvasHeight - 8);

        // 3. Celownik na pozycji kursora
        if (mousePos != null && player.getHp() > 0) {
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

        // 4. Ekran Game Over po śmierci gracza
        if (player.getHp() <= 0) {
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(0, 0, canvasWidth, canvasHeight);

            g2d.setColor(new Color(220, 60, 60));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 42));
            g2d.drawString("KONIEC GRY", canvasWidth / 2 - 130, canvasHeight / 2 - 20);

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
            g2d.drawString("Zdobyte punkty: " + score + " (Poziom " + level + ")", canvasWidth / 2 - 125, canvasHeight / 2 + 20);
            g2d.drawString("Wciśnij [R], aby zagrać ponownie", canvasWidth / 2 - 135, canvasHeight / 2 + 55);
        }
    }
}