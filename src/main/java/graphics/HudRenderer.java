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

    public void draw(Graphics2D g2d, Player player, int score, int level, int enemiesLeft, Point mousePos, int canvasWidth, int canvasHeight, int hudHeight) {
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Dedykowany górny pasek UI (poza planszą gry: y = 0 .. hudHeight)
        g2d.setColor(new Color(16, 17, 23));
        g2d.fillRect(0, 0, canvasWidth, hudHeight);

        // Linia oddzielająca pasek UI od planszy
        g2d.setColor(new Color(75, 80, 95));
        g2d.drawLine(0, hudHeight - 1, canvasWidth, hudHeight - 1);

        int barX = 16;
        int hpBarY = 10;
        int staminaBarY = 33;
        int barWidth = 210;
        int hpBarHeight = 18;
        int staminaBarHeight = 12;

        // Pasek HP (czerwony)
        g2d.setColor(new Color(60, 20, 20));
        g2d.fillRoundRect(barX, hpBarY, barWidth, hpBarHeight, 5, 5);

        double hpRatio = (double) player.getHp() / player.getMaxHp();
        g2d.setColor(hpRatio > 0.3 ? new Color(210, 50, 50) : new Color(255, 120, 0));
        g2d.fillRoundRect(barX, hpBarY, (int) (barWidth * hpRatio), hpBarHeight, 5, 5);

        g2d.setColor(Color.WHITE);
        g2d.drawRoundRect(barX, hpBarY, barWidth, hpBarHeight, 5, 5);

        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("HP: " + player.getHp() + " / " + player.getMaxHp(), barX + 66, hpBarY + 13);

        // Pasek Staminy (niebieski)
        g2d.setColor(new Color(18, 35, 65));
        g2d.fillRoundRect(barX, staminaBarY, barWidth, staminaBarHeight, 4, 4);

        double staminaRatio = player.getStamina() / player.getMaxStamina();
        g2d.setColor(staminaRatio >= 0.35 ? new Color(55, 155, 245) : new Color(90, 115, 150));
        g2d.fillRoundRect(barX, staminaBarY, (int) (barWidth * staminaRatio), staminaBarHeight, 4, 4);

        g2d.setColor(new Color(180, 215, 255));
        g2d.drawRoundRect(barX, staminaBarY, barWidth, staminaBarHeight, 4, 4);

        // Statystyki po prawej stronie górnego paska
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2d.drawString("Poziom: " + level, 260, 33);
        g2d.drawString("Wrogowie: " + enemiesLeft, 410, 33);

        g2d.setColor(new Color(240, 200, 75));
        g2d.drawString("Wynik: " + score, 590, 33);

        int buffY = 48;
        g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
        if (player.getSpeedBonusPercent() > 0) {
            g2d.setColor(new Color(90, 235, 110));
            g2d.drawString("Prędkość: +" + player.getSpeedBonusPercent() + "%", 260, buffY);
        }
        if (player.getBonusDamage() > 0) {
            g2d.setColor(new Color(255, 220, 60));
            g2d.drawString("Obrażenia: " + player.getAttackDamage() + " (+" + player.getBonusDamage() + ")", 410, buffY);
        }

        // 2. Dolny pasek podpowiedzi (poniżej kafelków mapy)
        g2d.setColor(new Color(16, 17, 23));
        g2d.fillRect(0, canvasHeight - 24, canvasWidth, 24);
        g2d.setColor(new Color(200, 205, 215));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("Ruch: WSAD  |  Dash: Spacja  |  Rzut mieczem: LPM  |  Dźwięk: M  |  Pauza: ESC", 15, canvasHeight - 7);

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
            g2d.fillRect(0, hudHeight, canvasWidth, canvasHeight - hudHeight);

            g2d.setColor(new Color(220, 60, 60));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 42));
            g2d.drawString("KONIEC GRY", canvasWidth / 2 - 130, canvasHeight / 2 - 10);

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("SansSerif", Font.BOLD, 18));
            g2d.drawString("Zdobyte punkty: " + score + " (Poziom " + level + ")", canvasWidth / 2 - 125, canvasHeight / 2 + 30);
            g2d.drawString("Wciśnij [R], aby zagrać ponownie", canvasWidth / 2 - 135, canvasHeight / 2 + 65);
        }
    }
}